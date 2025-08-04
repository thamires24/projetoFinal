package org.serratec.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.serratec.backend.DTO.EntregaResponseDTO;
import org.serratec.backend.DTO.EstoqueJogoResponseDTO;
import org.serratec.backend.DTO.JogoRequestDTO;
import org.serratec.backend.DTO.JogoResponseDTO;
import org.serratec.backend.DTO.ResultadoJogoDTO;
import org.serratec.backend.entity.Entrega;
import org.serratec.backend.entity.EstoqueJogo;
import org.serratec.backend.entity.Jogo;
import org.serratec.backend.entity.LoteEstoque;
import org.serratec.backend.entity.ResultadoJogo;
import org.serratec.backend.enums.JogoStatus;
import org.serratec.backend.enums.StatusEntrega;
import org.serratec.backend.enums.StatusPedido;
import org.serratec.backend.repository.EntregaRepository;
import org.serratec.backend.repository.JogoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;

@Service
public class JogoService {

    @Autowired
    private JogoRepository jogoRepository;
    
    @Autowired
    private JogoReceitaService jogoReceitaService;
    
    @Autowired
    private EstoqueService estoqueService;
    
    @Autowired
    private ResultadoService resultadoService;
    
    @Autowired
    private SseService sseService;
    
    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private EntregaRepository entregaRepository;
    
    private static final Long ID_CALABRESA = 5L;

    @Transactional
    public JogoResponseDTO criarJogo(JogoRequestDTO requestDTO) {
        Jogo jogo = new Jogo();
        jogo.setTempoTotal(requestDTO.getTempoTotal());
        jogo.setNumeroCiclos(requestDTO.getNumeroCiclos());
        jogo.setMaximoPizzas(requestDTO.getMaximoPizzas());
        jogo.setMinimoPizzas(requestDTO.getMinimoPizzas());
        jogo.setPontosPorPizzaProduzida(requestDTO.getPontosPorPizzaProduzida());
        jogo.setPontosPerdidosPorPizzaRejeitada(requestDTO.getPontosPerdidosPorPizzaRejeitada());
        jogo.setPontosPerdidosPorExcedenteEstoque(requestDTO.getPontosPerdidosPorExcedenteEstoque());
        jogo.setPontosPerdidosPorFaltaEstoque(requestDTO.getPontosPerdidosPorFaltaEstoque());
        jogo.setPontosPerdidosPorEstoquePerdido(requestDTO.getPontosPerdidosPorEstoquePerdido());
        Jogo jogoSalvo = jogoRepository.save(jogo);
        
        jogo.setStatus(JogoStatus.NAO_INICIADO);
        jogo.setTotalCiclosComEstoqueBaixo(0);
        jogo.setTotalEstoquePerdido(BigDecimal.ZERO);
        
        jogoReceitaService.associar(jogoSalvo.getId(), ID_CALABRESA);
        
        estoqueService.adicionarEstoquePorReceita(jogoSalvo.getId(), ID_CALABRESA);

        
        return new JogoResponseDTO(jogoSalvo);
    }

    
    public List<JogoResponseDTO> listarTodosJogos() {
        return jogoRepository.findAll().stream()
                .map(JogoResponseDTO::new)
                .collect(Collectors.toList());
    }

    
    public void deletarJogo(Long id) {
        if (!jogoRepository.existsById(id)) {
            throw new EntityNotFoundException("Jogo não encontrado com o ID: " + id);
        }
        jogoRepository.deleteById(id);
    }
    

    @Transactional 
    public JogoResponseDTO buscarJogoPorId(Long id) {
        Jogo jogo = jogoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Jogo não encontrado com o ID: " + id));
        return new JogoResponseDTO(jogo);
    }
    
    

@Transactional
    public void avancarCicloDoJogo(Long jogoId) {
        Jogo jogo = jogoRepository.findJogoWithPedidosById(jogoId)
                .orElseThrow(() -> new EntityNotFoundException("Jogo não encontrado com o ID: " + jogoId));

        if (jogo.getStatus() != JogoStatus.EM_ANDAMENTO) {
            return;
        }

        int cicloAtual = jogo.getCicloAtual();
        System.out.println("\n[AVANÇAR CICLO] Tick recebido. Jogo ID: " + jogoId + ". Finalizando o ciclo " + cicloAtual);

        processarFimDeCiclo(jogo, cicloAtual);

        if (cicloAtual >= jogo.getNumeroCiclos()) {
            System.out.println("[AVANÇAR CICLO] Jogo ID: " + jogoId + " completou o último ciclo (" + cicloAtual + "/" + jogo.getNumeroCiclos() + "). Finalizando...");
            finalizarJogo(jogo);
            return;
        }

        int proximoCiclo = cicloAtual + 1;
        jogo.setCicloAtual(proximoCiclo);
        
        System.out.println("[AVANÇAR CICLO] ATIVANDO lógicas para o início do ciclo " + proximoCiclo);
        jogo.getPedidos().stream()
            .filter(p -> p.getCicloGerado() == proximoCiclo && p.getStatus() == StatusPedido.PLANEJADO)
            .findFirst()
            .ifPresent(pedidoParaAtivar -> pedidoParaAtivar.setStatus(StatusPedido.PENDENTE));

        Jogo jogoAtualizado = jogoRepository.save(jogo);
        notificarFrontend(jogoAtualizado);

        System.out.println("[AVANÇAR CICLO] Ciclo " + proximoCiclo + " para o Jogo ID " + jogoId + " iniciado com sucesso.");
    }
    private void processarFimDeCiclo(Jogo jogo, int cicloQueTerminou) {
        if (cicloQueTerminou <= 0) {
            return; 
        }
        System.out.println("[AVANÇAR CICLO] Processando eventos de fim de ciclo para o ciclo " + cicloQueTerminou);

        pedidoService.rejeitarPedidoPendenteDoCiclo(jogo.getId(), cicloQueTerminou);

        List<Entrega> entregasAguardando = entregaRepository.findByEstoqueJogo_Jogo_IdAndStatus(jogo.getId(), StatusEntrega.AGUARDANDO_ENTREGA);
        for (Entrega entrega : entregasAguardando) {
            if (jogo.getCicloAtual() + 1 >= entrega.getCicloDisponivel()) { 
                System.out.println("[AVANÇAR CICLO] Entrega ID " + entrega.getId() + " agora está DISPONIVEL_PARA_RECEBIMENTO.");
                entrega.setStatus(StatusEntrega.DISPONIVEL_PARA_RECEBIMENTO);
                sseService.sendEventToJogo(jogo.getId().toString(), "entrega_disponivel", new EntregaResponseDTO(entrega));
            }
        }

        boolean houveAlteracaoDeEstoque = false;
        for (EstoqueJogo itemEstoque : jogo.getEstoque()) {
            if (itemEstoque.getEstoqueAtual().compareTo(itemEstoque.getEstoqueMinimo()) < 0) {
                jogo.setTotalCiclosComEstoqueBaixo(jogo.getTotalCiclosComEstoqueBaixo() + 1);
                System.out.println("[AVANÇAR CICLO] Jogo ID " + jogo.getId() + ": detectado estoque baixo para o item " + itemEstoque.getIngrediente().getNome());
            }

            List<LoteEstoque> lotesExpirados = itemEstoque.getLotes().stream()
                    .filter(lote -> lote.getCicloDeExpiracao() <= cicloQueTerminou)
                    .collect(Collectors.toList());

            if (!lotesExpirados.isEmpty()) {
                houveAlteracaoDeEstoque = true;
                BigDecimal quantidadePerdida = lotesExpirados.stream()
                        .map(LoteEstoque::getQuantidade)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                System.out.println("[AVANÇAR CICLO] Jogo ID " + jogo.getId() + ": " + quantidadePerdida + " do item " + itemEstoque.getIngrediente().getNome() + " expiraram.");
                
                if (jogo.getTotalEstoquePerdido() == null) {
                    jogo.setTotalEstoquePerdido(BigDecimal.ZERO);
                }
                jogo.setTotalEstoquePerdido(jogo.getTotalEstoquePerdido().add(quantidadePerdida));
                itemEstoque.getLotes().removeAll(lotesExpirados);
            }
        }

        if (houveAlteracaoDeEstoque) {
            System.out.println("[AVANÇAR CICLO] Enviando evento 'estoque_update' devido a alterações por validade.");
            EstoqueJogoResponseDTO estoqueAtualizadoDTO = estoqueService.listarPorJogoId(jogo.getId());
            sseService.sendEventToJogo(jogo.getId().toString(), "estoque_update", estoqueAtualizadoDTO);
        }
    }
    

    private void finalizarJogo(Jogo jogo) {
        jogo.setStatus(JogoStatus.FINALIZADO);
        

        pedidoService.rejeitarPedidosRestantes(jogo.getId());

        jogoRepository.save(jogo);
        
        notificarFrontend(jogo);
        
        resultadoService.enviarResultadosPorEmail(jogo.getId());
    }


    private void notificarFrontend(Jogo jogo) {
        sseService.sendEventToJogo(jogo.getId().toString(), "jogo_update", new JogoResponseDTO(jogo));
        
        ResultadoJogo resultado = resultadoService.calcularResultados(jogo);
        sseService.sendEventToJogo(jogo.getId().toString(), "pontuacao_update", new ResultadoJogoDTO(resultado));
    }
    
    @Transactional
    public JogoResponseDTO atualizarCampoJogo(Long jogoId, int campoId, String novoValor) {
        Jogo jogo = jogoRepository.findById(jogoId)
                .orElseThrow(() -> new EntityNotFoundException("Jogo não encontrado com o ID: " + jogoId));

        if (jogo.getStatus() != JogoStatus.NAO_INICIADO) {
            throw new ValidationException("Parâmetros do jogo só podem ser alterados antes do seu início.");
        }

        try {
            switch (campoId) {
                case 1: 
                    jogo.setTempoTotal(Integer.parseInt(novoValor));
                    break;
                case 2: 
                    jogo.setNumeroCiclos(Integer.parseInt(novoValor));
                    break;
                case 3: 
                    jogo.setMaximoPizzas(Integer.parseInt(novoValor));
                    break;
                case 4: 
                    jogo.setMinimoPizzas(Integer.parseInt(novoValor));
                    break;
                case 5: 
                    jogo.setPontosPorPizzaProduzida(Integer.parseInt(novoValor));
                    break;
                case 6: 
                    jogo.setPontosPerdidosPorPizzaRejeitada(Integer.parseInt(novoValor));
                    break;
                case 7: 
                    jogo.setPontosPerdidosPorExcedenteEstoque(Integer.parseInt(novoValor));
                    break;
                case 8: 
                    jogo.setPontosPerdidosPorFaltaEstoque(Integer.parseInt(novoValor));
                case 9: 
                    jogo.setPontosPerdidosPorEstoquePerdido(Integer.parseInt(novoValor));
                    break;
                    
                default:
                    throw new IllegalArgumentException("ID de campo inválido para Jogo: " + campoId + ". Use de 1 a 4.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O valor '" + novoValor + "' não é um número inteiro válido.", e);
        }

        Jogo jogoSalvo = jogoRepository.save(jogo);

        return new JogoResponseDTO(jogoSalvo);
    }
    
    @Transactional
    public JogoResponseDTO atualizarJogoCompleto(Long id, JogoRequestDTO requestDTO) {
        Jogo jogoExistente = jogoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Jogo não encontrado com o ID: " + id));

        if (jogoExistente.getStatus() != JogoStatus.NAO_INICIADO) {
            throw new ValidationException("Parâmetros do jogo só podem ser alterados antes do seu início.");
        }

        jogoExistente.setTempoTotal(requestDTO.getTempoTotal());
        jogoExistente.setNumeroCiclos(requestDTO.getNumeroCiclos());
        jogoExistente.setMaximoPizzas(requestDTO.getMaximoPizzas());
        jogoExistente.setMinimoPizzas(requestDTO.getMinimoPizzas());

        Jogo jogoAtualizado = jogoRepository.save(jogoExistente);
        return new JogoResponseDTO(jogoAtualizado);
    }
    
}