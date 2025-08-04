package org.serratec.backend.service;

import java.time.Duration;
import java.time.Instant; // PRECISA DESTE IMPORT
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import org.serratec.backend.controller.AuthController;
import org.serratec.backend.enums.JogoStatus;
import org.serratec.backend.repository.JogoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class GameTickService {

    @Autowired
    private JogoRepository jogoRepository;

    @Autowired
    private JogoService jogoService;

    @Autowired
    private TaskScheduler taskScheduler;

    private final Map<Long, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();
    
    // O construtor pode ser removido se AuthController não for usado aqui.
    // Se for usado para alguma lógica futura, pode permanecer.
    public GameTickService(AuthController authController) {}

    /**
     * Supervisor que encontra jogos ativos e cancela os finalizados.
     * Roda a cada 5 segundos e NÃO é transacional para ser rápido e não bloquear.
     */
    @Scheduled(fixedRate = 5000)
    public void gerenciarAgendamentosDeJogos() {
        System.out.println("\n--- [AGENDADOR] Verificando status dos jogos para gerenciar tarefas... ---");

        List<Long> jogosEmAndamentoIds = jogoRepository.findIdsByStatus(JogoStatus.EM_ANDAMENTO);

        // Agenda tarefas para novos jogos
        for (Long jogoId : jogosEmAndamentoIds) {
            if (!scheduledTasks.containsKey(jogoId)) {
                System.out.println("[AGENDADOR] Novo jogo ativo detectado. ID: " + jogoId + ". Agendando tick...");
                agendarTickParaJogo(jogoId);
            }
        }

        // Remove tarefas de jogos finalizados
        for (Long jogoIdAgendado : scheduledTasks.keySet()) {
            if (!jogosEmAndamentoIds.contains(jogoIdAgendado)) {
                System.out.println("[AGENDADOR] Jogo finalizado detectado. ID: " + jogoIdAgendado + ". Cancelando tick...");
                cancelarTickParaJogo(jogoIdAgendado);
            }
        }

        if (scheduledTasks.isEmpty()) {
            System.out.println("[AGENDADOR] Nenhum tick de jogo ativo no momento.");
        } else {
             System.out.println("[AGENDADOR] Total de ticks de jogos ativos: " + scheduledTasks.size());
        }
    }

    /**
     * Agenda a execução do avanço de ciclo com um DELAY INICIAL.
     */
    private void agendarTickParaJogo(Long jogoId) {
        jogoRepository.findById(jogoId).ifPresent(jogo -> {
            Integer numeroCiclos = jogo.getNumeroCiclos();
            if (numeroCiclos == null || numeroCiclos <= 0) {
                 System.err.println("[AGENDADOR] ERRO: Jogo ID " + jogoId + " possui numeroCiclos inválido.");
                 return;
            }

            long duracaoCicloMs = (long) ((double) jogo.getTempoTotal() * 60 * 1000) / numeroCiclos;
            if (duracaoCicloMs <= 0) {
                 System.err.println("[AGENDADOR] ERRO: Duração do ciclo calculada é zero ou negativa para o jogo ID " + jogoId);
                 return;
            }

            Runnable task = () -> {
                System.out.println(String.format("[TICK] Tarefa para Jogo ID %d ACIONADA em: %s", jogoId, LocalDateTime.now()));
                try {
                    jogoService.avancarCicloDoJogo(jogoId);
                } catch (Exception e) {
                    System.err.println("[TICK] ERRO ao processar o ciclo para o jogo ID: " + jogoId);
                    e.printStackTrace();
                }
            };
            
            // --- ESTA É A LÓGICA CORRETA E CRÍTICA ---
            // 1. Calcula o tempo de início para a PRIMEIRA execução.
            // Será o tempo atual + a duração de um ciclo.
            Instant startTime = Instant.now().plusMillis(duracaoCicloMs);

            System.out.println("[AGENDADOR] Jogo ID " + jogoId + " terá o primeiro tick em " + startTime.toString() + " e depois a cada " + duracaoCicloMs + "ms.");
            
            // 2. Usa a sobrecarga do método que aceita um tempo de início (startTime).
            // Trocamos scheduleWithFixedDelay por scheduleAtFixedRate para evitar acúmulo de atrasos.
            ScheduledFuture<?> future = taskScheduler.scheduleAtFixedRate(task, startTime, Duration.ofMillis(duracaoCicloMs));
            
            scheduledTasks.put(jogoId, future);
        });
    }

    private void cancelarTickParaJogo(Long jogoId) {
        ScheduledFuture<?> future = scheduledTasks.get(jogoId);
        if (future != null) {
            future.cancel(false);
            scheduledTasks.remove(jogoId);
            System.out.println("[AGENDADOR] Tick para o jogo ID " + jogoId + " foi cancelado com sucesso.");
        }
    }
}