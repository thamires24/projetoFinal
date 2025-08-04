package org.serratec.backend.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.serratec.backend.DTO.EntregaRequestDTO;
import org.serratec.backend.DTO.EntregaResponseDTO;
import org.serratec.backend.DTO.EstoqueResponseDTO;
import org.serratec.backend.entity.Entrega;
import org.serratec.backend.entity.EstoqueJogo;
import org.serratec.backend.entity.Jogo;
import org.serratec.backend.entity.LoteEstoque;
import org.serratec.backend.enums.JogoStatus;
import org.serratec.backend.enums.StatusEntrega;
import org.serratec.backend.exceptions.ResourceNotFoundException;
import org.serratec.backend.repository.EntregaRepository;
import org.serratec.backend.repository.EstoqueRepository;
import org.serratec.backend.repository.JogoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;

@Service
public class EntregaService {

    @Autowired 
    private EntregaRepository entregaRepository;
    
    @Autowired 
    private EstoqueRepository estoqueRepository;
    
    @Autowired 
    private JogoRepository jogoRepository;
    
    @Autowired
    private ResultadoService resultadoService;
    
    @Autowired
    private SseService sseService;

    @Autowired
    private EstoqueService estoqueService;
    
    private static final Logger logger = LoggerFactory.getLogger(EntregaService.class);
    
    @Transactional
    public EntregaResponseDTO pedirEntrega(EntregaRequestDTO requestDTO) {
        EstoqueJogo estoqueJogo = estoqueRepository.findById(requestDTO.getEstoqueId())
                .orElseThrow(() -> new ResourceNotFoundException("Item de estoque não encontrado."));

        logger.info("DEPURACAO 1: EstoqueJogo ID: {}, Unidade: {}", estoqueJogo.getId(), estoqueJogo.getUnidade());

        
        Jogo jogo = estoqueJogo.getJogo();
        if (jogo.getStatus() != JogoStatus.EM_ANDAMENTO) {
            throw new ValidationException("Só é possível pedir entregas para jogos em andamento.");
        }

        int cicloAtual = calcularCicloAtual(jogo);

        Entrega novaEntrega = new Entrega();
        novaEntrega.setEstoqueJogo(estoqueJogo);
        novaEntrega.setQuantidadePedida(requestDTO.getQuantidade());
        novaEntrega.setStatus(StatusEntrega.AGUARDANDO_ENTREGA);
        novaEntrega.setCicloDoPedido(cicloAtual);
        novaEntrega.setCicloDisponivel(cicloAtual + estoqueJogo.getLeadTime());
        
        
        Entrega entregaSalva = entregaRepository.save(novaEntrega);
        
        String unidadeCarregada = null;
        if (entregaSalva.getEstoqueJogo() != null) {
            unidadeCarregada = entregaSalva.getEstoqueJogo().getUnidade();
            logger.info("DEPURACAO 2: Unidade carregada de entregaSalva.getEstoqueJogo(): {}", unidadeCarregada);
        } else {
            logger.warn("DEPURACAO 2: entregaSalva.getEstoqueJogo() é null!");
        }
        
        EntregaResponseDTO entregaResponse = new EntregaResponseDTO(entregaSalva);

        logger.info("DEPURACAO 3: Unidade no EntregaResponseDTO: {}", entregaResponse.getUnidade());

        
        sseService.sendEventToJogo(
                entregaSalva.getEstoqueJogo().getJogo().getId().toString(),
                "entrega_update",
                entregaResponse
        );

        return entregaResponse;
    }

    @Transactional
    public EntregaResponseDTO receberEntrega(Long entregaId) {
        Entrega entrega = entregaRepository.findById(entregaId)
                .orElseThrow(() -> new ResourceNotFoundException("Entrega não encontrada."));

        if (entrega.getStatus() == StatusEntrega.CANCELADA) {
            throw new ValidationException("Esta entrega foi cancelada e não pode ser recebida.");
       }
        
        atualizarStatusEntrega(entrega);

        if (entrega.getStatus() != StatusEntrega.DISPONIVEL_PARA_RECEBIMENTO) {
            throw new ValidationException("Esta entrega ainda não está disponível para recebimento. Fica disponível no ciclo " + entrega.getCicloDisponivel());
        }

        EstoqueJogo estoqueJogo = entrega.getEstoqueJogo();
        BigDecimal estoqueAtual = estoqueJogo.getEstoqueAtual();
        BigDecimal estoqueMax = estoqueJogo.getEstoqueMax();
        BigDecimal espacoDisponivel = estoqueMax.subtract(estoqueAtual);

        BigDecimal quantidadeAReceber = entrega.getQuantidadePedida();
        BigDecimal quantidadeRealmenteAdicionada = quantidadeAReceber.min(espacoDisponivel);
        BigDecimal novoEstoque = estoqueAtual.add(quantidadeRealmenteAdicionada);
        BigDecimal excedente = quantidadeAReceber.subtract(quantidadeRealmenteAdicionada);

        if (quantidadeRealmenteAdicionada.compareTo(BigDecimal.ZERO) > 0) {
            LoteEstoque novoLote = new LoteEstoque();
            int cicloDeEntrada = calcularCicloAtual(estoqueJogo.getJogo());

            novoLote.setEstoqueJogo(estoqueJogo);
            novoLote.setQuantidade(quantidadeRealmenteAdicionada);
            novoLote.setCicloDeEntrada(cicloDeEntrada);
            novoLote.setCicloDeExpiracao(cicloDeEntrada + estoqueJogo.getValidadeEmCiclos());
            
            estoqueJogo.getLotes().add(novoLote);
        }

        entrega.setEstoqueAntesDoRecebimento(estoqueAtual);
        entrega.setEstoqueDepoisDoRecebimento(novoEstoque);
        entrega.setQuantidadeExcedente(excedente);
        entrega.setCicloDoRecebimento(calcularCicloAtual(estoqueJogo.getJogo()));
        entrega.setStatus(StatusEntrega.CONCLUIDA);
        
        resultadoService.calcularResultados(estoqueJogo.getJogo());
        EstoqueResponseDTO sseDto = new EstoqueResponseDTO(estoqueJogo);
        sseDto.setEstoqueAtual(novoEstoque); 

        sseService.sendEventToJogo(
                entrega.getEstoqueJogo().getJogo().getId().toString(), 
                "item_update", 
                sseDto
            );
        
        int capacidade = estoqueService.calcularQuantidadeProduzidaTotal(entrega.getEstoqueJogo().getJogo());
        
        Map<String, Object> capacidadeUpdate = new HashMap<>();
        capacidadeUpdate.put("capacidadeDeProducao", capacidade);

        sseService.sendEventToJogo(
            entrega.getEstoqueJogo().getJogo().getId().toString(),
            "capacidade_update",
            capacidadeUpdate
        );
        System.out.println("[RECEBER ENTREGA] Enviando a nova capacidade de produção: " + capacidade + " CapacidadeUpdate: " + capacidadeUpdate);

        
        return new EntregaResponseDTO(entregaRepository.save(entrega));
    }

    public List<EntregaResponseDTO> listarEntregasPorJogo(Long jogoId) {
        if (!jogoRepository.existsById(jogoId)) {
            throw new ResourceNotFoundException("Jogo não encontrado.");
        }
        List<Entrega> entregas = entregaRepository.findByEstoqueJogo_Jogo_Id(jogoId);

        entregas.forEach(this::atualizarStatusEntrega);
        entregaRepository.saveAll(entregas);

        return entregas.stream()
                .sorted(Comparator.comparing(Entrega::getId).reversed())
                .map(EntregaResponseDTO::new)
                .collect(Collectors.toList());
    }

    private void atualizarStatusEntrega(Entrega entrega) {
        if (entrega.getStatus() == StatusEntrega.AGUARDANDO_ENTREGA) {
            Jogo jogo = entrega.getEstoqueJogo().getJogo();
            if (jogo.getStatus() == JogoStatus.EM_ANDAMENTO) {
                int cicloAtual = calcularCicloAtual(jogo);
                if (cicloAtual >= entrega.getCicloDisponivel()) {
                    entrega.setStatus(StatusEntrega.DISPONIVEL_PARA_RECEBIMENTO);
                }
            }
        }
    }
    
    @Transactional
    public EntregaResponseDTO buscarEAtualizarEntrega(Long entregaId) {
        Entrega entrega = entregaRepository.findById(entregaId)
                .orElseThrow(() -> new ResourceNotFoundException("Entrega não encontrada com ID: " + entregaId));
        
        atualizarStatusEntrega(entrega);
        
        Entrega entregaSalva = entregaRepository.save(entrega);
        
        return new EntregaResponseDTO(entregaSalva);
    }
    
    @Transactional
    public EntregaResponseDTO cancelarEntrega(Long entregaId) {
        Entrega entrega = entregaRepository.findById(entregaId)
                .orElseThrow(() -> new ResourceNotFoundException("Entrega não encontrada com ID: " + entregaId));

        if (entrega.getStatus() != StatusEntrega.AGUARDANDO_ENTREGA) {
            throw new ValidationException("Não é possível cancelar esta entrega. Status atual: " + entrega.getStatus());
        }

        entrega.setStatus(StatusEntrega.CANCELADA);
        Entrega entregaSalva = entregaRepository.save(entrega);
        EntregaResponseDTO responseDTO = new EntregaResponseDTO(entregaSalva);

        sseService.sendEventToJogo(
                entrega.getEstoqueJogo().getJogo().getId().toString(),
                "entrega_update",
                responseDTO
        );

        return responseDTO;
    }

    private int calcularCicloAtual(Jogo jogo) {
        long duracaoCicloEmSegundos = (long) jogo.getTempoTotal() * 60 / jogo.getNumeroCiclos();
        if (duracaoCicloEmSegundos <= 0) return 1;
        long segundosDesdeOInicio = Duration.between(jogo.getDataInicio(), LocalDateTime.now()).getSeconds();
        return (int) (segundosDesdeOInicio / duracaoCicloEmSegundos) + 1;
    }
}