package org.serratec.backend.service;

import org.serratec.backend.config.AsyncConfig; 
import org.springframework.scheduling.annotation.Async; 
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SseService {

    private final Map<String, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public SseEmitter addEmitter(String jogoId) {
        SseEmitter emitter = new SseEmitter(3600_000L); // 1 hora de timeout

        this.emitters.computeIfAbsent(jogoId, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> removeEmitter(jogoId, emitter));
        emitter.onTimeout(() -> removeEmitter(jogoId, emitter));
        emitter.onError(e -> removeEmitter(jogoId, emitter));

        try {
            emitter.send(SseEmitter.event().name("connect").data("Conexão estabelecida!"));
        } catch (IOException e) {
            removeEmitter(jogoId, emitter);
        }
        return emitter;
    }

    public void removeEmitter(String jogoId, SseEmitter emitter) {
        List<SseEmitter> jogoEmitters = this.emitters.get(jogoId);
        if (jogoEmitters != null) {
            jogoEmitters.remove(emitter);
            if (jogoEmitters.isEmpty()) {
                this.emitters.remove(jogoId);
            }
        }
    }

    @Async(AsyncConfig.SSE_EXECUTOR)
    public void sendEventToJogo(String jogoId, String eventName, Object data) {
        List<SseEmitter> jogoEmitters = this.emitters.get(jogoId);
        if (jogoEmitters == null || jogoEmitters.isEmpty()) {
            System.out.println("[SSE Service] Nenhum cliente conectado ao jogo " + jogoId + " para receber o evento " + eventName);
            return;
        }
        
        System.out.println("[SSE Service] Enviando evento '" + eventName + "' para " + jogoEmitters.size() + " cliente(s) no jogo " + jogoId);
        
        List<SseEmitter> deadEmitters = new CopyOnWriteArrayList<>();
        jogoEmitters.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(data));
            } catch (IOException e) {
                deadEmitters.add(emitter);
                System.err.println("[SSE Service] Erro ao enviar evento para o cliente. Marcando para remoção: " + e.getMessage());
            }
        });
        deadEmitters.forEach(emitter -> removeEmitter(jogoId, emitter));
    }
}