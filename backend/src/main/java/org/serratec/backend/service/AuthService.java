package org.serratec.backend.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.serratec.backend.DTO.LoginRequest;
import org.serratec.backend.DTO.LoginResponse;
import org.serratec.backend.DTO.RedefinirSenhaRequestDTO;
import org.serratec.backend.config.JwtUtil;
import org.serratec.backend.entity.Aluno;
import org.serratec.backend.entity.PasswordResetToken;
import org.serratec.backend.entity.Professor;
import org.serratec.backend.entity.Usuario;
import org.serratec.backend.enums.Role;
import org.serratec.backend.exceptions.ResourceNotFoundException;
import org.serratec.backend.repository.AlunoRepository;
import org.serratec.backend.repository.PasswordResetTokenRepository;
import org.serratec.backend.repository.ProfessorRepository;
import org.serratec.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository; 

    @Autowired
    private AlunoRepository alunoRepository; 
    
    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;
    
    @Autowired
    private EmailService emailService;

    public LoginResponse login(LoginRequest request) {
    	Usuario usuario = usuarioRepository.findByEmail(request.email())
    			.orElseThrow(() -> new ResourceNotFoundException("Usuario não encontrado com o email " + request.email()));

        if (!passwordEncoder.matches(request.senha(), usuario.getPassword())) {
            throw new IllegalArgumentException("Credenciais inválidas");
        }

        Boolean primeiroAcesso = false;
        
        String nome = "User";
        
        Long id = 0L;
        System.out.println(usuario.getId());
        if (usuario.getRole() == Role.ROLE_PROFESSOR) {
            Professor professor = professorRepository.findByUsuario(usuario)
                    .orElseThrow(() -> new ResourceNotFoundException("Perfil de professor não encontrado."));
            nome = professor.getNome();
            id = professor.getId();
            primeiroAcesso = professor.getPrimeiroAcesso();
            if (!professor.getAutorizado()) {
                throw new DisabledException("Conta de professor pendente de autorização.");
            }
        } 
        else if (usuario.getRole() == Role.ROLE_ALUNO) {
        	Aluno aluno = alunoRepository.findByUsuario(usuario)
                    .orElseThrow(() -> new ResourceNotFoundException("Perfil de aluno não encontrado."));
            primeiroAcesso = aluno.getPrimeiroAcesso();
            nome = aluno.getNome();
            id = aluno.getId();
        }

        String token = jwtUtil.generateToken(usuario);

        return new LoginResponse(token, primeiroAcesso, usuario.getRole().name(), id, nome, usuario.getId());
    }
    
    @Transactional
    public void alterarSenhaPrimeiroAcesso(Long usuarioId, String novaSenha) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o ID " + usuarioId));
        
        boolean primeiroAcesso = false;

        if(usuario.getRole() == Role.ROLE_PROFESSOR) {
        	Professor professor = professorRepository.findByUsuario(usuario)
                    .orElseThrow(() -> new ResourceNotFoundException("Perfil de professor não encontrado para o usuário." + usuario + "com usuario id = " + usuarioId));
            primeiroAcesso = professor.getPrimeiroAcesso();
        	if (!primeiroAcesso) {
                throw new IllegalArgumentException("Este aluno já alterou sua senha de primeiro acesso.");
            }
        	professor.setPrimeiroAcesso(false);
        	professorRepository.save(professor);
        }else if(usuario.getRole() == Role.ROLE_ALUNO) {
        	Aluno aluno = alunoRepository.findByUsuario(usuario)
                    .orElseThrow(() -> new ResourceNotFoundException("Perfil de aluno não encontrado para o usuário." + usuario + "com usuario id = " + usuarioId));
            primeiroAcesso = aluno.getPrimeiroAcesso();
            if (!primeiroAcesso) {
                throw new IllegalArgumentException("Este aluno já alterou sua senha de primeiro acesso.");
            }
            aluno.setPrimeiroAcesso(false);
            alunoRepository.save(aluno);
        }
        
        

        if (novaSenha == null || novaSenha.trim().isEmpty()) {
            throw new IllegalArgumentException("A nova senha não pode ser vazia.");
        }
        if (novaSenha.length() < 8) {
            throw new IllegalArgumentException("A nova senha deve ter no mínimo 8 caracteres.");
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));

        usuarioRepository.save(usuario);
        
    }
    
    @Transactional
    public void solicitarRedefinicaoSenha(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o email " + email));

        passwordResetTokenRepository.findByUsuario(usuario).ifPresent(passwordResetTokenRepository::delete);

        String token = UUID.randomUUID().toString();
        int validadeHoras = 1; 
        LocalDateTime expiryDate = LocalDateTime.now().plusHours(validadeHoras);

        PasswordResetToken resetToken = new PasswordResetToken(token, usuario, expiryDate);
        passwordResetTokenRepository.save(resetToken);

        String nomeUsuario;
        if (usuario.getRole() == Role.ROLE_ALUNO) {
            nomeUsuario = alunoRepository.findByUsuario(usuario)
                                        .map(Aluno::getNome)
                                        .orElse(usuario.getEmail()); 
        } else if (usuario.getRole() == Role.ROLE_PROFESSOR) {
            nomeUsuario = professorRepository.findByUsuario(usuario)
                                            .map(Professor::getNome)
                                            .orElse(usuario.getEmail());
        } else {
            nomeUsuario = usuario.getEmail();
        }

        emailService.enviarEmailRedefinirSenha(usuario.getEmail(), nomeUsuario, token, validadeHoras);
    }

    @Transactional
    public void redefinirSenha(RedefinirSenhaRequestDTO request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new IllegalArgumentException("Token de redefinição de senha inválido ou expirado."));

        if (resetToken.isExpired()) {
            passwordResetTokenRepository.delete(resetToken);
            throw new IllegalArgumentException("Token de redefinição de senha expirado. Solicite um novo.");
        }

        Usuario usuario = resetToken.getUsuario();

        if (request.novaSenha() == null || request.novaSenha().trim().isEmpty()) {
            throw new IllegalArgumentException("A nova senha não pode ser vazia.");
        }
        if (request.novaSenha().length() < 6) {
            throw new IllegalArgumentException("A nova senha deve ter no mínimo 6 caracteres.");
        }

        usuario.setSenha(passwordEncoder.encode(request.novaSenha()));
        usuarioRepository.save(usuario);

        passwordResetTokenRepository.delete(resetToken);
    }

}