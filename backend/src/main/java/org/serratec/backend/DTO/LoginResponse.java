package org.serratec.backend.DTO;

public record LoginResponse(String token, boolean primeiroAcesso, String role, Long id, String nome, Long userId) {

}
