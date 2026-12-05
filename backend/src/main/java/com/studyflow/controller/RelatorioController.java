package com.studyflow.controller;

import com.studyflow.config.UsuarioAtual;
import com.studyflow.dto.Dtos.*;
import com.studyflow.model.SituacaoAtividade;
import com.studyflow.model.TipoAtividade;
import com.studyflow.service.ConsultaService;
import com.studyflow.service.ConsultaService.Filtro;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {
    private final ConsultaService consultas;
    private final UsuarioAtual usuarioAtual;

    public RelatorioController(ConsultaService consultas, UsuarioAtual usuarioAtual) {
        this.consultas = consultas; this.usuarioAtual = usuarioAtual;
    }

    @GetMapping
    public RelatorioResponse relatorio(@RequestParam(required = false) String busca,
             @RequestParam(required = false) Long disciplinaId,
             @RequestParam(required = false) TipoAtividade tipo,
             @RequestParam(defaultValue = "TODAS") SituacaoAtividade situacao,
             @RequestParam(required = false) LocalDate inicio,
             @RequestParam(required = false) LocalDate fim) {
        return consultas.relatorio(usuarioAtual.get().getId(),
                new Filtro(busca, disciplinaId, tipo, situacao, inicio, fim));
    }

    @GetMapping(value = "/exportar.csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportar(@RequestParam(defaultValue = "atividades") String formato,
             @RequestParam(required = false) String busca,
             @RequestParam(required = false) Long disciplinaId,
             @RequestParam(required = false) TipoAtividade tipo,
             @RequestParam(defaultValue = "TODAS") SituacaoAtividade situacao,
             @RequestParam(required = false) LocalDate inicio,
             @RequestParam(required = false) LocalDate fim) {
        if (!formato.equals("atividades") && !formato.equals("sessoes"))
            throw new com.studyflow.exception.RegraNegocioException("Selecione atividades ou sessões para exportar.");
        RelatorioResponse r = relatorio(busca, disciplinaId, tipo, situacao, inicio, fim);
        StringBuilder csv = new StringBuilder("\uFEFF"); // BOM: UTF-8 reconhecido pelo Excel
        if (formato.equals("atividades")) {
            linha(csv, "ID", "Atividade", "Disciplina", "Tipo", "Prazo", "Tempo estimado (min)", "Dificuldade", "Situação");
            r.atividades().forEach(a -> linha(csv, a.id(), a.titulo(), a.disciplinaNome(), a.tipo(),
                    a.prazo(), a.tempoEstimadoMin(), a.dificuldade(), a.concluida() ? "Concluída" : "Pendente"));
        } else {
            linha(csv, "ID", "Atividade", "Disciplina", "Data do estudo", "Minutos planejados", "Minutos realizados", "Situação");
            r.sessoes().forEach(s -> linha(csv, s.id(), s.atividadeTitulo(), s.disciplinaNome(),
                    s.dataEstudo(), s.minutosPlanejados(), s.minutosRealizados(), s.concluida() ? "Concluída" : "Pendente"));
        }
        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=studyflow-" + formato + ".csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(bytes);
    }

    private static void linha(StringBuilder s, Object... colunas) {
        for (int i = 0; i < colunas.length; i++) {
            if (i > 0) s.append(';');
            String dado = colunas[i] == null ? "" : colunas[i].toString();
            // Evita execução de fórmulas ao abrir CSV no Excel/LibreOffice.
            String primeiraParte = dado.stripLeading();
            if (!primeiraParte.isEmpty() && "=+-@".indexOf(primeiraParte.charAt(0)) >= 0) dado = "'" + dado;
            s.append('"').append(dado.replace("\"", "\"\"")).append('"');
        }
        s.append("\r\n");
    }
}
