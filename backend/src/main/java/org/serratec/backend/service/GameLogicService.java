package org.serratec.backend.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.serratec.backend.DTO.JogoResponseDTO;
import org.serratec.backend.entity.Jogo;
import org.serratec.backend.entity.Pedido;
import org.serratec.backend.entity.Receita;
import org.serratec.backend.enums.JogoStatus;
import org.serratec.backend.enums.StatusPedido;
import org.serratec.backend.repository.JogoRepository;
import org.serratec.backend.repository.PedidoRepository;
import org.serratec.backend.repository.ReceitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Sse;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;

@Service
public class GameLogicService {

    @Autowired 
    private JogoRepository jogoRepository;
    
    @Autowired 
    private PedidoRepository pedidoRepository;
    
    @Autowired 
    private ReceitaRepository receitaRepository;
    
    @Autowired
    private SseService sseService;

    @Transactional
    public Jogo iniciarJogo(Long jogoId) {
        Jogo jogo = jogoRepository.findById(jogoId)
                .orElseThrow(() -> new EntityNotFoundException("Jogo com ID " + jogoId + " não encontrado."));

        if (jogo.getStatus() != JogoStatus.NAO_INICIADO) {
            throw new ValidationException("Este jogo já foi iniciado ou finalizado.");
        }

        jogo.setStatus(JogoStatus.EM_ANDAMENTO);
        jogo.setDataInicio(LocalDateTime.now());
        jogo.setCicloAtual(1);
        

        List<Pedido> pedidosGerados = new ArrayList<>();
        for (int i = 1; i <= jogo.getNumeroCiclos(); i++) {
            StatusPedido statusInicial = (i == 1) ? StatusPedido.PENDENTE : StatusPedido.PLANEJADO;
            Receita receita = receitaRepository.findById(4L).orElseThrow();
            int quantidade = ThreadLocalRandom.current().nextInt(jogo.getMinimoPizzas(), jogo.getMaximoPizzas() + 1);

            Pedido pedido = new Pedido();
            pedido.setJogo(jogo);
            pedido.setNomeReceita(receita.getNome());
            pedido.setQuantidadePizzas(quantidade);
            pedido.setDataPedido(LocalDateTime.now());
            pedido.setCicloGerado(i);
            pedido.setStatus(statusInicial);
            pedidosGerados.add(pedido);
        }

        List<Pedido> pedidosSalvos = pedidoRepository.saveAll(pedidosGerados);

        for (Pedido pedido : pedidosSalvos) {
            String codigo = gerarCodigoCustomizado(pedido);
            pedido.setCodigoPedido(codigo);
        }

        pedidoRepository.saveAll(pedidosSalvos);

        jogo.setPedidos(pedidosSalvos);
        return jogoRepository.save(jogo);
    }

  

    private String gerarCodigoCustomizado(Pedido pedido) {
        long id = pedido.getId();
        long pedidosNoJogo = pedidoRepository.countByJogoId(pedido.getJogo().getId());
        long pedidosTotais = pedidoRepository.count();
        char letraAleatoria = (char) (new Random().nextInt(26) + 'A');

        return String.format("#%d%c%d%c%d", id, letraAleatoria, pedidosNoJogo, letraAleatoria, pedidosTotais);
    }
    
//    @Transactional
//    public Pedido gerarPedidoParaCiclo(Jogo jogo, long cicloNumero) {
//        Receita receitaDoPedido = receitaRepository.findById(4L).get(); 
//
//        int minPizzas = jogo.getMinimoPizzas(); 
//        int maxPizzas = jogo.getMaximoPizzas();
//        int quantidade = ThreadLocalRandom.current().nextInt(minPizzas, maxPizzas + 1);
//
//        Pedido novoPedido = new Pedido();
//        novoPedido.setJogo(jogo);
//        novoPedido.setNomeReceita(receitaDoPedido.getNome());
//        novoPedido.setQuantidadePizzas(quantidade);
//        novoPedido.setDataPedido(LocalDateTime.now());
//        novoPedido.setStatus(StatusPedido.PENDENTE);
//        novoPedido.setCicloGerado(jogo.calcularCicloAtual());
//        Pedido pedidoSalvo = pedidoRepository.save(novoPedido);
//
//        String codigo = gerarCodigoCustomizado(pedidoSalvo);
//        pedidoSalvo.setCodigoPedido(codigo);
//
//        return pedidoRepository.save(pedidoSalvo);
//    }
    
    @Transactional
    public Jogo pausarCiclo(Long jogoId) {
        Jogo jogo = jogoRepository.findById(jogoId)
                .orElseThrow(() -> new EntityNotFoundException("Jogo não encontrado com ID: " + jogoId));

        if (jogo.getStatus() != JogoStatus.EM_ANDAMENTO) {
            throw new ValidationException("O jogo não está em andamento.");
        }

        if (jogo.isCicloPausado()) {
            throw new ValidationException("O ciclo já está pausado.");
        }

        jogo.setCicloPausado(true);
        jogo.setDataPausaCiclo(LocalDateTime.now());

        Jogo jogoSalvo = jogoRepository.save(jogo);
        sseService.sendEventToJogo(jogoId.toString(), "jogo_update", new JogoResponseDTO(jogoSalvo));
        return jogoSalvo;
    }

    @Transactional
    public Jogo retomarCiclo(Long jogoId) {
        Jogo jogo = jogoRepository.findById(jogoId)
                .orElseThrow(() -> new EntityNotFoundException("Jogo não encontrado com ID: " + jogoId));

        if (jogo.getStatus() != JogoStatus.EM_ANDAMENTO) {
            throw new ValidationException("O jogo não está em andamento.");
        }

        if (!jogo.isCicloPausado()) {
            throw new ValidationException("O ciclo não está pausado para ser retomado.");
        }
        
        // Calcula a duração da pausa do ciclo
        Duration duracaoPausa = Duration.between(jogo.getDataPausaCiclo(), LocalDateTime.now());

        // Adiciona a duração da pausa ao início do ciclo para "empurrar" o tempo de término para frente
        jogo.setDataInicioCicloAtual(jogo.getDataInicioCicloAtual().plus(duracaoPausa));
        
        jogo.setCicloPausado(false);
        jogo.setDataPausaCiclo(null);

        Jogo jogoSalvo = jogoRepository.save(jogo);
        sseService.sendEventToJogo(jogoId.toString(), "jogo_update", new JogoResponseDTO(jogoSalvo));
        return jogoSalvo;
    }
    
}