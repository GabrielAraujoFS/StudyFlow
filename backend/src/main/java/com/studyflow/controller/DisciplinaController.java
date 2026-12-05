package com.studyflow.controller;

import com.studyflow.config.UsuarioAtual;
import com.studyflow.dto.Dtos.*;
import com.studyflow.exception.RecursoNaoEncontradoException;
import com.studyflow.exception.RegraNegocioException;
import com.studyflow.model.Disciplina;
import com.studyflow.model.Usuario;
import com.studyflow.repository.DisciplinaRepository;
import com.studyflow.service.AuditoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CRUD principal da Sprint 03 — RF03 / UC03. */
@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {
    private final DisciplinaRepository repo;
    private final UsuarioAtual usuarioAtual;
    private final AuditoriaService auditoria;

    public DisciplinaController(DisciplinaRepository repo, UsuarioAtual usuarioAtual, AuditoriaService auditoria) {
        this.repo = repo; this.usuarioAtual = usuarioAtual; this.auditoria = auditoria;
    }

    @GetMapping
    public List<DisciplinaResponse> listar() {
        return repo.findByUsuarioIdOrderByNome(usuarioAtual.get().getId())
                .stream().map(DisciplinaResponse::de).toList();
    }

    @GetMapping("/{id}")
    public DisciplinaResponse buscar(@PathVariable Long id) {
        return DisciplinaResponse.de(obter(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public DisciplinaResponse criar(@Valid @RequestBody DisciplinaRequest r) {
        Usuario u = usuarioAtual.get();
        String nome = r.nome().trim();
        if (repo.existsByUsuarioIdAndNomeIgnoreCase(u.getId(), nome)) {
            throw new RegraNegocioException("Você já cadastrou uma disciplina com este nome.");
        }
        Disciplina d = new Disciplina();
        d.setUsuario(u);
        preencher(d, r, nome);
        d = repo.save(d);
        auditoria.registrar(u.getId(), "CRIAR", "DISCIPLINA", d.getId(), "Cadastrou disciplina: " + d.getNome());
        return DisciplinaResponse.de(d);
    }

    @PutMapping("/{id}")
    @Transactional
    public DisciplinaResponse atualizar(@PathVariable Long id, @Valid @RequestBody DisciplinaRequest r) {
        Disciplina d = obter(id);
        String nome = r.nome().trim();
        if (!d.getNome().equalsIgnoreCase(nome)
                && repo.existsByUsuarioIdAndNomeIgnoreCase(d.getUsuario().getId(), nome)) {
            throw new RegraNegocioException("Você já cadastrou uma disciplina com este nome.");
        }
        preencher(d, r, nome);
        d = repo.save(d);
        auditoria.registrar(usuarioAtual.get().getId(), "EDITAR", "DISCIPLINA", d.getId(), "Atualizou disciplina: " + d.getNome());
        return DisciplinaResponse.de(d);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void excluir(@PathVariable Long id) {
        Disciplina d = obter(id);
        repo.delete(d); // remove também atividades e sessões da disciplina
        auditoria.registrar(usuarioAtual.get().getId(), "EXCLUIR", "DISCIPLINA", id, "Excluiu disciplina: " + d.getNome());
    }

    private Disciplina obter(Long id) {
        return repo.findByIdAndUsuarioId(id, usuarioAtual.get().getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada."));
    }

    private void preencher(Disciplina d, DisciplinaRequest r, String nome) {
        d.setNome(nome);
        d.setDificuldade(r.dificuldade());
        d.setDesempenho(r.desempenho());
    }
}
