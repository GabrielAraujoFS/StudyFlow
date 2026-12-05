package com.studyflow.controller;

import com.studyflow.config.UsuarioAtual;
import com.studyflow.dto.Dtos.*;
import com.studyflow.service.PlanejamentoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Módulo 2 (Sprint 05): endpoints do planejamento inteligente. */
@RestController
@RequestMapping("/api")
public class PlanejamentoController {
    private final PlanejamentoService service;
    private final UsuarioAtual usuarioAtual;

    public PlanejamentoController(PlanejamentoService service, UsuarioAtual usuarioAtual) {
        this.service = service; this.usuarioAtual = usuarioAtual;
    }

    @GetMapping("/planejamento/prioridades")
    public List<PrioridadeResponse> prioridades() {
        return service.prioridades(usuarioAtual.get().getId());
    }

    @PostMapping("/planejamento/gerar")
    public PlanejamentoResponse gerar() {
        return service.gerar(usuarioAtual.get().getId());
    }

    @GetMapping("/planejamento")
    public List<SessaoResponse> listar() {
        return service.listar(usuarioAtual.get().getId());
    }

    @PatchMapping("/sessoes/{id}/concluir")
    public SessaoResponse concluir(@PathVariable Long id, @Valid @RequestBody(required = false) ConcluirSessaoRequest r) {
        return service.concluirSessao(usuarioAtual.get().getId(), id, r == null ? null : r.minutosRealizados());
    }

    @GetMapping("/progresso")
    public ProgressoResponse progresso() {
        return service.progresso(usuarioAtual.get().getId());
    }

    @GetMapping("/recomendacoes")
    public List<String> recomendacoes() {
        return service.recomendacoes(usuarioAtual.get().getId());
    }
}
