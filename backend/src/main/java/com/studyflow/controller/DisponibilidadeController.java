package com.studyflow.controller;

import com.studyflow.config.UsuarioAtual;
import com.studyflow.dto.Dtos.*;
import com.studyflow.exception.RegraNegocioException;
import com.studyflow.model.Disponibilidade;
import com.studyflow.model.Usuario;
import com.studyflow.repository.DisponibilidadeRepository;
import com.studyflow.service.AuditoriaService;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Módulo 1 (Sprint 04): tempo disponível por dia da semana — RF07 / UC05. */
@RestController
@RequestMapping("/api/disponibilidade")
public class DisponibilidadeController {
    private final DisponibilidadeRepository repo;
    private final UsuarioAtual usuarioAtual;
    private final AuditoriaService auditoria;

    public DisponibilidadeController(DisponibilidadeRepository repo, UsuarioAtual usuarioAtual, AuditoriaService auditoria) {
        this.repo = repo; this.usuarioAtual = usuarioAtual; this.auditoria = auditoria;
    }

    @GetMapping
    public List<DisponibilidadeItem> listar() {
        return semana(usuarioAtual.get().getId());
    }

    @PutMapping
    @Transactional
    public List<DisponibilidadeItem> salvar(@Valid @RequestBody DisponibilidadeRequest r) {
        if (new HashSet<>(r.itens().stream().map(DisponibilidadeItem::diaSemana).toList()).size() != r.itens().size()) {
            throw new RegraNegocioException("Há dias da semana repetidos na disponibilidade.");
        }
        Usuario u = usuarioAtual.get();
        for (DisponibilidadeItem item : r.itens()) {
            Disponibilidade d = repo.findByUsuarioIdAndDiaSemana(u.getId(), item.diaSemana()).orElseGet(() -> {
                Disponibilidade nova = new Disponibilidade();
                nova.setUsuario(u);
                nova.setDiaSemana(item.diaSemana());
                return nova;
            });
            d.setMinutosDisponiveis(item.minutosDisponiveis());
            repo.save(d);
        }
        auditoria.registrar(u.getId(), "EDITAR", "DISPONIBILIDADE", null,
                "Atualizou a disponibilidade semanal de estudos");
        return semana(u.getId());
    }

    /** Sempre devolve os 7 dias (dias sem cadastro aparecem com 0 minutos). */
    private List<DisponibilidadeItem> semana(Long usuarioId) {
        Map<Integer, Integer> mapa = repo.findByUsuarioIdOrderByDiaSemana(usuarioId).stream()
                .collect(Collectors.toMap(Disponibilidade::getDiaSemana, Disponibilidade::getMinutosDisponiveis));
        List<DisponibilidadeItem> lista = new ArrayList<>();
        for (int dia = 1; dia <= 7; dia++) lista.add(new DisponibilidadeItem(dia, mapa.getOrDefault(dia, 0)));
        return lista;
    }
}
