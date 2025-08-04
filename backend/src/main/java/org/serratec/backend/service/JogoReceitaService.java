package org.serratec.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.serratec.backend.DTO.ReceitaResponseDTO;
import org.serratec.backend.entity.Jogo;
import org.serratec.backend.entity.JogoReceita;
import org.serratec.backend.entity.Receita;
import org.serratec.backend.exceptions.ResourceNotFoundException;
import org.serratec.backend.repository.JogoReceitaRepository;
import org.serratec.backend.repository.JogoRepository;
import org.serratec.backend.repository.ReceitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
public class JogoReceitaService {
    @Autowired private JogoRepository jogoRepository;
    @Autowired private ReceitaRepository receitaRepository;
    @Autowired private JogoReceitaRepository jogoReceitaRepository;

    public String associar(Long jogoId, Long receitaId) {
        Jogo jogo = jogoRepository.findById(jogoId).orElseThrow(() -> new ResourceNotFoundException("Jogo não encontrado"));
        Receita receita = receitaRepository.findById(receitaId).orElseThrow(() -> new ResourceNotFoundException("Receita não encontrada"));

        if (jogoReceitaRepository.existsByJogoIdAndReceitaId(jogoId, receitaId)) {
            return "Associação já existe.";
        }
        
        JogoReceita jogoReceita = new JogoReceita();
        jogoReceita.setJogo(jogo);
        jogoReceita.setReceita(receita);
        jogoReceitaRepository.save(jogoReceita);
        return "Receita '" + receita.getNome() + "' associada ao jogo com ID " + jogo.getId() + " com sucesso.";
    }
    
    public String desassociar(Long jogoId, Long receitaId) {
        JogoReceita jogoReceita = jogoReceitaRepository.findByJogoIdAndReceitaId(jogoId, receitaId)
            .orElseThrow(() -> new ResourceNotFoundException("Associação não encontrada"));

        jogoReceitaRepository.delete(jogoReceita);
        return "Receita desassociada do jogo com sucesso.";
    }
    
    public List<ReceitaResponseDTO> listarReceitasDoJogo(Long jogoId) {
        List<JogoReceita> associacoes = jogoReceitaRepository.findByJogoId(jogoId);

        return associacoes.stream()
            .map(jogoReceita -> new ReceitaResponseDTO(jogoReceita.getReceita()))
            .collect(Collectors.toList());
    }

    @Transactional
    public void removerIngredienteDeReceitasDoJogo(Long jogoId, Long ingredienteId) {
        List<JogoReceita> associacoes = jogoReceitaRepository.findByJogoId(jogoId);

        List<Receita> receitasDoJogo = associacoes.stream()
                .map(JogoReceita::getReceita)
                .collect(Collectors.toList());

        for (Receita receita : receitasDoJogo) {
            boolean foiRemovido = receita.getIngredientes().removeIf(
                ingredienteReceita -> ingredienteReceita.getIngrediente().getId().equals(ingredienteId)
            );

            if (foiRemovido) {
                receitaRepository.save(receita);
            }
        }
    }
    
}