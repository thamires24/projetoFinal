
package org.serratec.backend.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.activation.DataSource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remetente;

    @Value("${app.frontend.url}")
    private String frontendBaseUrl;


    public void enviarEmailComTemplate(String para, String assunto, String templatePath, Map<String, String> variaveis) {
        
        enviarEmailComTemplate(para, assunto, templatePath, variaveis, null, null);
    }


    public void enviarEmailComTemplate(String para, String assunto, String templatePath, Map<String, String> variaveis, byte[] anexoBytes, String nomeAnexo) {
        try {
            
            String html = carregarTemplate(templatePath, variaveis);

            MimeMessage message = mailSender.createMimeMessage();
            
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(para);
            helper.setSubject(assunto);
            helper.setText(html, true); 
            helper.setFrom(remetente);

            
            if (anexoBytes != null && nomeAnexo != null && !nomeAnexo.isEmpty()) {
                DataSource dataSource = new ByteArrayDataSource(anexoBytes, "application/pdf"); 
                helper.addAttachment(nomeAnexo, dataSource);
            }

            mailSender.send(message);
        } catch (MessagingException | IOException e) {
            
            throw new RuntimeException("Erro ao enviar e-mail com template: " + e.getMessage(), e);
        }
    }


    private String carregarTemplate(String caminho, Map<String, String> variaveis) throws IOException {
        var resource = new ClassPathResource(caminho);
        String conteudo = Files.readString(resource.getFile().toPath(), StandardCharsets.UTF_8);
        for (var entry : variaveis.entrySet()) {
            
            conteudo = conteudo.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return conteudo;
    }

    


    public void enviarEmailSenhaProvisoria(String para, String nome, String senha) {
        Map<String, String> variaveis = new HashMap<>();
        variaveis.put("nome", nome);
        variaveis.put("senha", senha);
        enviarEmailComTemplate(para, "Sua Senha Provisória - Pizza Stock Manager", "templates/senha-provisoria-template.html", variaveis);
    }


    public void enviarEmailRedefinirSenha(String para, String nome, String token, int validadeHoras) {
        String resetUrl = frontendBaseUrl + "/redefinir-senha?token=" + token;

        Map<String, String> variaveis = new HashMap<>();
        variaveis.put("nome", nome);
        variaveis.put("resetUrl", resetUrl);
        variaveis.put("validadeHoras", String.valueOf(validadeHoras));

        enviarEmailComTemplate(para, "Redefinição de Senha - Pizza Stock Manager", "templates/redefinir-senha-template.html", variaveis);
    }


    public void enviarEmailResultadoJogo(String para, String nomeUsuario, Long idJogo, int pontuacaoFinal, byte[] pdfBytes) {
        Map<String, String> variaveis = new HashMap<>();
        variaveis.put("nomeUsuario", nomeUsuario);
        variaveis.put("idJogo", String.valueOf(idJogo)); 
        variaveis.put("pontuacaoFinal", String.valueOf(pontuacaoFinal));

        String assunto = "Resultados do Jogo ID '" + idJogo + "' - Pizza Stock Manager";
        String nomeAnexo = "relatorio_jogo_" + idJogo + ".pdf"; 

        
        enviarEmailComTemplate(para, assunto, "templates/email-resultado-jogo-template.html", variaveis, pdfBytes, nomeAnexo);
    }
}
