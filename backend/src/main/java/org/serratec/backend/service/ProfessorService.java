package org.serratec.backend.service;

import java.util.HashSet;
import java.util.Map;

import org.serratec.backend.DTO.AlunoRequest;
import org.serratec.backend.DTO.AlunoResponse;
import org.serratec.backend.DTO.ProfessorRequestDTO;
import org.serratec.backend.DTO.ProfessorResponseDTO;
import org.serratec.backend.entity.Aluno;
import org.serratec.backend.entity.Professor;
import org.serratec.backend.entity.Usuario;
import org.serratec.backend.enums.Role;
import org.serratec.backend.exceptions.DuplicateResourceException;
import org.serratec.backend.repository.ProfessorRepository;
import org.serratec.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfessorService {

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private EmailService emailService;
    
    
    @Transactional
    public ProfessorResponseDTO criar(ProfessorRequestDTO request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email já cadastrado.");
        }

        Usuario novoUsuario = new Usuario();
        novoUsuario.setEmail(request.email());
        novoUsuario.setRole(Role.ROLE_PROFESSOR); 
        String senhaProvisoria = gerarSenhaProvisoria();
        novoUsuario.setSenha(passwordEncoder.encode(senhaProvisoria));

        Professor professor = new Professor();
        professor.setNome(request.nome());
        professor.setPrimeiroAcesso(true);
        professor.setUsuario(novoUsuario); 
        professor.setAutorizado(true);
        

        professorRepository.save(professor);

        enviarEmailPrimeiroAcesso(professor, senhaProvisoria);

        return new ProfessorResponseDTO(
        		professor.getId(),
        		professor.getNome(),
                professor.getUsuario().getEmail(), 
                professor.getUsuario().getRole().name(),
                professor.getPrimeiroAcesso()
        );
    }

    private String gerarSenhaProvisoria() {
        int tamanho = 8;
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder senha = new StringBuilder();
        for (int i = 0; i < tamanho; i++) {
            int index = (int) (Math.random() * chars.length());
            senha.append(chars.charAt(index));
        }
        return senha.toString();
    }

    private void enviarEmailPrimeiroAcesso(Professor professor, String senhaProvisoria) {
        Map<String, String> variaveis = Map.of(
                "nome", professor.getNome(),
                "senha", senhaProvisoria
        );

        emailService.enviarEmailComTemplate(
        		professor.getUsuario().getEmail(),
                "Acesso Inicial - Sistema de Professores",
                "templates/senha-provisoria-template.html",
                variaveis
        );
    }
    
}