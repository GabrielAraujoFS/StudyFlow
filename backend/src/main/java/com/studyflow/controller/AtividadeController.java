package com.studyflow.controller;

import com.studyflow.config.UsuarioAtual;
import com.studyflow.dto.Dtos.*;
import com.studyflow.exception.RecursoNaoEncontradoException;
import com.studyflow.exception.RegraNegocioException;
import com.studyflow.model.Atividade;
import com.studyflow.repository.AtividadeRepository;
import com.studyflow.repository.DisciplinaRepository;
import com.studyflow.repository.SessaoEstudoRepository;
import com.studyflow.model.SituacaoAtividade;
import com.studyflow.model.TipoAtividade;
import com.studyflow.service.AuditoriaService;
import com.studyflow.service.ConsultaService;
import com.studyflow.service.ConsultaService.Filtro;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Módulo 1 (Sprint 04): atividades, provas e trabalhos — RF04 / RF05 / UC04 / UC09. */
@RestController
@RequestMapping("/api/atividades")
public class AtividadeController {
    private final AtividadeRepository repo;
    private final DisciplinaRepository disciplinas;
    private final SessaoEstudoRepository sessoes;
    private final UsuarioAtual usuarioAtual;
    private final ConsultaService consultas;
    private final AuditoriaService auditoria;

    public AtividadeController(AtividadeRepository repo, DisciplinaRepository disciplinas,
                               SessaoEstudoRepository sessoes, UsuarioAtual usuarioAtual,
                               ConsultaService consultas, AuditoriaService auditoria) {
        this.repo = repo; this.disciplinas = disciplinas; this.sessoes = sessoes; this.usuarioAtual = usuarioAtual;
        this.consultas = consultas; this.auditoria = auditoria;
    }

    @GetMapping
    public List<AtividadeResponse> listar(@RequestParam(required = false) String busca,
            @RequestParam(required = false) Long disciplinaId,
            @RequestParam(required = false) TipoAtividade tipo,
            @RequestParam(defaultValue = "TODAS") SituacaoAtividade situacao,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim) {
        return consultas.pesquisar(usuarioAtual.get().getId(),
                new Filtro(busca, disciplinaId, tipo, situacao, inicio, fim));
    }

    @GetMapping("/{id}")
    public AtividadeResponse buscar(@PathVariable Long id) {
        return AtividadeResponse.de(obter(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AtividadeResponse criar(@Valid @RequestBody AtividadeRequest r) {
        if (r.prazo().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("O prazo não pode estar no passado.");
        }
        Atividade a = new Atividade();
        preencher(a, r);
        a = repo.save(a);
        auditoria.registrar(usuarioAtual.get().getId(), "CRIAR", "ATIVIDADE", a.getId(), "Cadastrou atividade: " + a.getTitulo());
        return AtividadeResponse.de(a);
    }

    @PutMapping("/{id}")
    @Transactional
    public AtividadeResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtividadeRequest r) {
        Atividade a = obter(id);
        if (!r.prazo().equals(a.getPrazo()) && r.prazo().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("O prazo não pode estar no passado.");
        }
        preencher(a, r);
        sessoes.deleteByAtividadeIdAndConcluidaFalse(a.getId()); // dados mudaram: o planejamento deve ser gerado de novo
        a = repo.save(a);
        auditoria.registrar(usuarioAtual.get().getId(), "EDITAR", "ATIVIDADE", a.getId(), "Atualizou atividade: " + a.getTitulo());
        return AtividadeResponse.de(a);
    }

    @PatchMapping("/{id}/concluida")
    @Transactional
    public AtividadeResponse marcarConcluida(@PathVariable Long id, @RequestParam(defaultValue = "true") boolean valor) {
        Atividade a = obter(id);
        a.setConcluida(valor);
        if (valor) sessoes.deleteByAtividadeIdAndConcluidaFalse(a.getId()); // sem sessões pendentes
        a = repo.save(a);
        auditoria.registrar(usuarioAtual.get().getId(), valor ? "CONCLUIR" : "REABRIR", "ATIVIDADE", a.getId(),
                (valor ? "Concluiu atividade: " : "Reabriu atividade: ") + a.getTitulo());
        return AtividadeResponse.de(a);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void excluir(@PathVariable Long id) {
        Atividade a = obter(id);
        repo.delete(a);
        auditoria.registrar(usuarioAtual.get().getId(), "EXCLUIR", "ATIVIDADE", id, "Excluiu atividade: " + a.getTitulo());
    }

    private Atividade obter(Long id) {
        return repo.findByIdAndDisciplinaUsuarioId(id, usuarioAtual.get().getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada."));
    }

    private void preencher(Atividade a, AtividadeRequest r) {
        a.setDisciplina(disciplinas.findByIdAndUsuarioId(r.disciplinaId(), usuarioAtual.get().getId())
                .orElseThrow(() -> new RegraNegocioException("Disciplina inválida. Selecione uma disciplina sua.")));
        a.setTitulo(r.titulo().trim());
        a.setTipo(r.tipo());
        a.setDescricao(r.descricao() == null || r.descricao().isBlank() ? null : r.descricao().trim());
        a.setPrazo(r.prazo());
        a.setTempoEstimadoMin(r.tempoEstimadoMin());
        a.setDificuldade(r.dificuldade());
    }
}
