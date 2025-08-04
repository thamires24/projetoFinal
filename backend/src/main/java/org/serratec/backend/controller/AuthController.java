package org.serratec.backend.controller;

import org.serratec.backend.DTO.AlterarSenhaRequestDTO;
import org.serratec.backend.DTO.LoginRequest;
import org.serratec.backend.DTO.LoginResponse;
import org.serratec.backend.DTO.RedefinirSenhaRequestDTO;
import org.serratec.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

	@Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PatchMapping("/primeiro-acesso/alterar-senha")
    public ResponseEntity<String> alterarSenhaPrimeiroAcesso(@RequestBody AlterarSenhaRequestDTO request) {
        authService.alterarSenhaPrimeiroAcesso(request.usuarioId(), request.novaSenha());
        return ResponseEntity.ok("Senha alterada com sucesso! Seu primeiro acesso foi concluído.");
    }
    
    @PostMapping("/solicitar-redefinicao-senha")
    public ResponseEntity<String> solicitarRedefinicaoSenha(@RequestBody String email) {
        authService.solicitarRedefinicaoSenha(email);
        return ResponseEntity.ok("Se o email estiver cadastrado, um link de redefinição de senha foi enviado.");
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<String> redefinirSenha(@RequestBody RedefinirSenhaRequestDTO request) {
        authService.redefinirSenha(request);
        return ResponseEntity.ok("Senha redefinida com sucesso!");
    }
    
}
