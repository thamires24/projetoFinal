package org.serratec.backend.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.serratec.backend.DTO.EstoqueJogoResponseDTO;
import org.serratec.backend.DTO.PedidoResponseDTO;
import org.serratec.backend.DTO.ResultadoJogoDTO;
import org.serratec.backend.entity.EstoqueJogo;
import org.serratec.backend.entity.Jogo;
import org.serratec.backend.entity.LoteEstoque;
import org.serratec.backend.entity.Pedido;
import org.serratec.backend.entity.Receita;
import org.serratec.backend.entity.ReceitaIngrediente;
import org.serratec.backend.entity.ResultadoJogo;
import org.serratec.backend.enums.StatusPedido;
import org.serratec.backend.exceptions.ResourceNotFoundException;
import org.serratec.backend.repository.JogoRepository;
import org.serratec.backend.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;

@Service
public class PedidoService {

    @Autowired 
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private JogoRepository jogoRepository;
    
    @Autowired
    private ResultadoService resultadoService;
    
    @Autowired
    private SseService sseService;
    
    @Autowired
    private EstoqueService estoqueService;

    @Transactional
    public PedidoResponseDTO produzirPedido(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com ID: " + pedidoId));

        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new ValidationException("Este pedido não está pendente e não pode ser produzido. Status atual: " + pedido.getStatus());
        }

        Jogo jogo = pedido.getJogo();
        int quantidadePizzas = pedido.getQuantidadePizzas();
        
        if (jogo.getReceitas() == null || jogo.getReceitas().isEmpty()) {
            throw new ValidationException("O jogo não possui receita para produzir o pedido.");
        }
        Receita receita = jogo.getReceitas().get(0).getReceita();
        List<ReceitaIngrediente> ingredientesDaReceita = receita.getIngredientes();

        Map<Long, EstoqueJogo> mapaEstoque = jogo.getEstoque().stream()
                .collect(Collectors.toMap(e -> e.getIngrediente().getId(), e -> e));

        for (ReceitaIngrediente ingredienteNecessario : ingredientesDaReceita) {
            Long idIngrediente = ingredienteNecessario.getIngrediente().getId();
            BigDecimal totalNecessario = ingredienteNecessario.getQuantidade().multiply(new BigDecimal(quantidadePizzas));
            
            EstoqueJogo itemEmEstoque = mapaEstoque.get(idIngrediente);

            if (itemEmEstoque == null) {
                throw new ValidationException("Estoque para o ingrediente '" + ingredienteNecessario.getIngrediente().getNome() + "' não existe no jogo.");
            }

            if (itemEmEstoque.getEstoqueAtual().compareTo(totalNecessario) < 0) {
                throw new ValidationException("Estoque insuficiente para o ingrediente '" + ingredienteNecessario.getIngrediente().getNome() + 
                                              "'. Necessário: " + totalNecessario + ", Disponível: " + itemEmEstoque.getEstoqueAtual());
            }
        }
        
        for (ReceitaIngrediente ingredienteNecessario : ingredientesDaReceita) {
            BigDecimal totalADebitar = ingredienteNecessario.getQuantidade().multiply(new BigDecimal(quantidadePizzas));
            EstoqueJogo itemEmEstoque = mapaEstoque.get(ingredienteNecessario.getIngrediente().getId());

            List<LoteEstoque> lotesOrdenados = itemEmEstoque.getLotes().stream()
                    .sorted(Comparator.comparing(LoteEstoque::getCicloDeExpiracao))
                    .collect(Collectors.toList());

            for (LoteEstoque lote : lotesOrdenados) {
                BigDecimal aDebitarDesteLote = totalADebitar.min(lote.getQuantidade());
                
                lote.setQuantidade(lote.getQuantidade().subtract(aDebitarDesteLote));
                totalADebitar = totalADebitar.subtract(aDebitarDesteLote);

                if (totalADebitar.compareTo(BigDecimal.ZERO) == 0) {
                    break; 
                }
            }
            itemEmEstoque.getLotes().removeIf(lote -> lote.getQuantidade().compareTo(BigDecimal.ZERO) == 0);
        }

        pedido.setStatus(StatusPedido.CONCLUIDO);
        
        pedidoRepository.save(pedido);
        
        ResultadoJogo resultado = resultadoService.calcularResultados(jogo);
        ResultadoJogoDTO resultadoDTO = new ResultadoJogoDTO(resultado);

        
        PedidoResponseDTO pedidoResponse = new PedidoResponseDTO(pedido);
        
        sseService.sendEventToJogo(jogo.getId().toString(), "pedido_concluido", pedidoResponse);
        EstoqueJogoResponseDTO novoEstoque = estoqueService.listarPorJogoId(pedido.getJogo().getId());
        sseService.sendEventToJogo(jogo.getId().toString(), "estoque_update", novoEstoque);
        sseService.sendEventToJogo(jogo.getId().toString(), "pontuacao_update", resultadoDTO);
        System.out.println("[PRODUZIR PEDIDO] Evento 'pedido_produzido' e 'estoque_update' enviados para o frontend.");

        return pedidoResponse;
    }

    public PedidoResponseDTO rejeitarPedido(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
        pedido.setStatus(StatusPedido.REJEITADO);

        Pedido pedidoSalvo = pedidoRepository.save(pedido);
        
        ResultadoJogo resultado = resultadoService.calcularResultados(pedido.getJogo());
        ResultadoJogoDTO resultadoDTO = new ResultadoJogoDTO(resultado);


        PedidoResponseDTO pedidoResponse = new PedidoResponseDTO(pedidoSalvo);

        sseService.sendEventToJogo(pedido.getJogo().getId().toString(), "pedido_concluido", pedidoResponse);
        sseService.sendEventToJogo(pedido.getJogo().getId().toString(), "pontuacao_update", resultadoDTO);


        return pedidoResponse;
    }
    
    public PedidoResponseDTO buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .map(PedidoResponseDTO::new)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com ID: " + id));
    }

    public List<PedidoResponseDTO> listarPorJogo(Long jogoId) {
        if (!jogoRepository.existsById(jogoId)) {
            throw new ResourceNotFoundException("Jogo não encontrado com ID: " + jogoId);
        }
        return pedidoRepository.findByJogoId(jogoId).stream()
                .map(PedidoResponseDTO::new)
                .collect(Collectors.toList());
    }

    public List<PedidoResponseDTO> listarTodos() {
        return pedidoRepository.findAll().stream()
                .map(PedidoResponseDTO::new)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void rejeitarPedidoPendenteDoCiclo(Long jogoId, int ciclo) {
        Jogo jogo = jogoRepository.findById(jogoId)
                .orElseThrow(() -> new ResourceNotFoundException("Jogo não encontrado ao tentar rejeitar pedido do ciclo: " + jogoId));

        // Filtra os pedidos do jogo para encontrar o alvo certo
        jogo.getPedidos().stream()
            .filter(p -> p.getCicloGerado() == ciclo && p.getStatus() == StatusPedido.PENDENTE)
            .findFirst() // Pega o primeiro (e único) que corresponde
            .ifPresent(pedidoParaRejeitar -> {
                System.out.println("[Pedido Service] Rejeitando por tempo o pedido " + pedidoParaRejeitar.getCodigoPedido() + " do ciclo " + ciclo);
                rejeitarPedido(pedidoParaRejeitar.getId()); // Reutiliza sua lógica de rejeição existente
            });
    }
    
    @Transactional
    public void rejeitarPedidosRestantes(Long jogoId) {
        Jogo jogo = jogoRepository.findById(jogoId)
            .orElseThrow(() -> new ResourceNotFoundException("Jogo não encontrado ao tentar rejeitar pedidos restantes: " + jogoId));

        System.out.println("[Pedido Service] Rejeitando todos os pedidos restantes para o jogo finalizado " + jogoId);

        // Filtra por todos os pedidos que não estão em um estado final
        jogo.getPedidos().stream()
            .filter(p -> p.getStatus() == StatusPedido.PENDENTE || p.getStatus() == StatusPedido.PLANEJADO)
            .forEach(pedidoParaRejeitar -> {
                rejeitarPedido(pedidoParaRejeitar.getId()); // Reutiliza sua lógica de rejeição existente
            });
    }
}