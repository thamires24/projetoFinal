package org.serratec.backend.controller;

import org.serratec.backend.DTO.ResultadoJogoDTO;
import org.serratec.backend.service.ResultadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/resultados")
public class ResultadoJogoController {

    @Autowired
    private ResultadoService resultadoService;

    @GetMapping("/jogo/{jogoId}")
    public ResponseEntity<ResultadoJogoDTO> buscarResultadoPorJogo(@PathVariable Long jogoId) {
        return ResponseEntity.ok(resultadoService.buscarPorJogoId(jogoId));
    }
    
    @PostMapping("/{jogoId}/enviar-email")
    public ResponseEntity<String> enviarResultadosPorEmail(@PathVariable Long jogoId) {
        try {
            resultadoService.enviarResultadosPorEmail(jogoId);
            return ResponseEntity.ok("E-mails de resultados enviados com sucesso para o jogo ID: " + jogoId);
        } catch (Exception e) {
            System.err.println("Erro ao enviar e-mails de resultados para o jogo ID " + jogoId + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao enviar e-mails de resultados: " + e.getMessage());
        }
    }
    
}