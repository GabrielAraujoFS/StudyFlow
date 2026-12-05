package com.studyflow.controller;

import com.studyflow.config.UsuarioAtual;
import com.studyflow.dto.Dtos.HistoricoResponse;
import com.studyflow.service.AuditoriaService;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/historico")
public class HistoricoController {
    private final AuditoriaService auditoria;
    private final UsuarioAtual usuarioAtual;

    public HistoricoController(AuditoriaService auditoria, UsuarioAtual usuarioAtual) {
        this.auditoria = auditoria; this.usuarioAtual = usuarioAtual;
    }

    @GetMapping
    public List<HistoricoResponse> consultar(@RequestParam(required = false) String busca,
            @RequestParam(required = false) String acao,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim) {
        return auditoria.consultar(usuarioAtual.get().getId(), busca, acao, inicio, fim);
    }
}
