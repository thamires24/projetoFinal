package org.serratec.backend.service;

import com.lowagie.text.DocumentException;
import org.serratec.backend.entity.Jogo;
import org.serratec.backend.entity.ResultadoJogo;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class PdfService {


    public byte[] gerarPdfResultadoJogo(ResultadoJogo resultadoJogo) throws IOException, DocumentException {
        
        String htmlContent = carregarTemplatePdf("templates/resultado-jogo-pdf-template.html", resultadoJogo);

        
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        
        ITextRenderer renderer = new ITextRenderer();
        
        renderer.setDocumentFromString(htmlContent);
        
        renderer.layout();
        
        renderer.createPDF(os);
        
        return os.toByteArray();
    }

    private String carregarTemplatePdf(String caminho, ResultadoJogo resultadoJogo) throws IOException {
        
        var resource = new ClassPathResource(caminho);
        
        String conteudo = Files.readString(resource.getFile().toPath(), StandardCharsets.UTF_8);

        
        DecimalFormat df = new DecimalFormat("#,##0.00");

        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String dataGeracao = LocalDateTime.now().format(dateFormatter);

        
        Map<String, String> variaveis = new HashMap<>();
        
        
        variaveis.put("idJogo", String.valueOf(resultadoJogo.getJogo().getId()));
        variaveis.put("pontuacaoFinal", String.valueOf(resultadoJogo.getPontuacaoFinal()));
        variaveis.put("pedidosProduzidos", String.valueOf(resultadoJogo.getTotalPedidosProduzidos()));
        variaveis.put("pedidosRejeitados", String.valueOf(resultadoJogo.getTotalPedidosRejeitados()));
        variaveis.put("pizzasProduzidas", String.valueOf(resultadoJogo.getTotalPizzasProduzidas()));
        variaveis.put("pizzasRejeitadas", String.valueOf(resultadoJogo.getTotalPizzasRejeitadas()));
        variaveis.put("entregasPedidas", String.valueOf(resultadoJogo.getTotalEntregasPedidas()));
        variaveis.put("estoqueExcedenteTotal", df.format(resultadoJogo.getTotalEstoqueExcedente()));
        variaveis.put("pontosPerdidosFaltaEstoque", String.valueOf(resultadoJogo.getTotalPontosPerdidosFaltaEstoque()));
        variaveis.put("estoquesPerdidos", df.format(resultadoJogo.getTotalEstoquesPerdidos()));
        variaveis.put("pontosPerdidosEstoquePerdido", String.valueOf(resultadoJogo.getTotalPontosPerdidosEstoquePerdido()));
        variaveis.put("dataGeracao", dataGeracao); 

        
        Jogo jogo = resultadoJogo.getJogo();
        variaveis.put("pontosPorPizzaProduzida", String.valueOf(jogo.getPontosPorPizzaProduzida()));
        variaveis.put("pontosPerdidosPorPizzaRejeitada", String.valueOf(jogo.getPontosPerdidosPorPizzaRejeitada()));
        variaveis.put("pontosPerdidosPorExcedenteEstoque", String.valueOf(jogo.getPontosPerdidosPorExcedenteEstoque()));
        variaveis.put("pontosPerdidosPorFaltaEstoque", String.valueOf(jogo.getPontosPerdidosPorFaltaEstoque()));
        variaveis.put("pontosPerdidosPorEstoquePerdido", String.valueOf(jogo.getPontosPerdidosPorEstoquePerdido()));
        variaveis.put("totalCiclosComEstoqueBaixo", String.valueOf(jogo.getTotalCiclosComEstoqueBaixo()));

        
        for (Map.Entry<String, String> entry : variaveis.entrySet()) {
            conteudo = conteudo.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return conteudo;
    }
}
