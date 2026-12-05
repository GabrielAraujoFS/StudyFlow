package com.studyflow.service;

import com.studyflow.dto.Dtos.*;
import com.studyflow.exception.RegraNegocioException;
import com.studyflow.model.*;
import com.studyflow.repository.AtividadeRepository;
import com.studyflow.repository.SessaoEstudoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Todas as consultas respeitam o usuário autenticado e compartilham os mesmos filtros. */
@Service
public class ConsultaService {
    public record Filtro(String busca, Long disciplinaId, TipoAtividade tipo,
                         SituacaoAtividade situacao, LocalDate inicio, LocalDate fim) {}

    private final AtividadeRepository atividades;
    private final SessaoEstudoRepository sessoes;

    public ConsultaService(AtividadeRepository atividades, SessaoEstudoRepository sessoes) {
        this.atividades = atividades; this.sessoes = sessoes;
    }

    @Transactional(readOnly = true)
    public List<AtividadeResponse> pesquisar(Long usuarioId, Filtro f) {
        return consultarAtividades(usuarioId, f).stream().map(AtividadeResponse::de).toList();
    }

    private List<Atividade> consultarAtividades(Long usuarioId, Filtro f) {
        if (f.inicio() != null && f.fim() != null && f.inicio().isAfter(f.fim()))
            throw new RegraNegocioException("A data inicial não pode ser posterior à data final.");
        String busca = f.busca() == null || f.busca().isBlank() ? null : f.busca().trim();
        return atividades.consultar(usuarioId, busca, f.disciplinaId(), f.tipo(),
                f.situacao() == null ? "TODAS" : f.situacao().name(),
                f.inicio(), f.fim(), LocalDate.now());
    }

    @Transactional(readOnly = true)
    public RelatorioResponse relatorio(Long usuarioId, Filtro f) {
        List<Atividade> itens = consultarAtividades(usuarioId, f);
        Set<Long> ids = itens.stream().map(Atividade::getId).collect(Collectors.toSet());
        // Consulta limitada ao dono antes de cruzar registros, preservando isolamento entre contas.
        List<SessaoEstudo> estudo = sessoes.findByAtividadeDisciplinaUsuarioIdOrderByDataEstudoAscIdAsc(usuarioId)
                .stream().filter(s -> ids.contains(s.getAtividade().getId()))
                .filter(s -> f.inicio() == null || !s.getDataEstudo().isBefore(f.inicio()))
                .filter(s -> f.fim() == null || !s.getDataEstudo().isAfter(f.fim()))
                .toList();
        LocalDate hoje = LocalDate.now();
        int concluidas = (int) itens.stream().filter(Atividade::isConcluida).count();
        int atrasadas = (int) itens.stream().filter(a -> !a.isConcluida() && a.getPrazo().isBefore(hoje)).count();
        int realizadas = estudo.stream().filter(SessaoEstudo::isConcluida)
                .mapToInt(SessaoEstudo::getMinutosRealizados).sum();

        Map<Long, List<Atividade>> porDisciplina = itens.stream().collect(
                Collectors.groupingBy(a -> a.getDisciplina().getId()));
        Map<Long, Integer> minutosPorDisciplina = estudo.stream()
                .filter(SessaoEstudo::isConcluida)
                .collect(Collectors.groupingBy(s -> s.getAtividade().getDisciplina().getId(),
                        Collectors.summingInt(SessaoEstudo::getMinutosRealizados)));
        List<ResumoDisciplina> disciplinas = porDisciplina.values().stream()
                .map(da -> {
                    Disciplina d = da.get(0).getDisciplina();
                    return new ResumoDisciplina(d.getId(), d.getNome(), da.size(),
                            (int) da.stream().filter(Atividade::isConcluida).count(),
                            minutosPorDisciplina.getOrDefault(d.getId(), 0));
                }).sorted(Comparator.comparing(ResumoDisciplina::nome)).toList();
        List<ResumoTipo> tipos = Arrays.stream(TipoAtividade.values()).map(t ->
                new ResumoTipo(t, (int) itens.stream().filter(a -> a.getTipo() == t).count())).toList();

        Map<LocalDate, Integer> porData = estudo.stream().filter(SessaoEstudo::isConcluida)
                .collect(Collectors.groupingBy(SessaoEstudo::getDataEstudo,
                        Collectors.summingInt(SessaoEstudo::getMinutosRealizados)));
        List<TempoDia> ultimosSeteDias = new ArrayList<>();
        LocalDate fimGrafico = f.fim() == null ? hoje : f.fim();
        for (int i = 6; i >= 0; i--) {
            LocalDate dia = fimGrafico.minusDays(i);
            ultimosSeteDias.add(new TempoDia(dia, porData.getOrDefault(dia, 0)));
        }
        return new RelatorioResponse(itens.size(), concluidas, itens.size() - concluidas, atrasadas,
                estudo.size(), (int) estudo.stream().filter(SessaoEstudo::isConcluida).count(),
                estudo.stream().mapToInt(SessaoEstudo::getMinutosPlanejados).sum(), realizadas,
                disciplinas, tipos, ultimosSeteDias,
                itens.stream().map(AtividadeResponse::de).toList(),
                estudo.stream().map(SessaoResponse::de).toList());
    }
}
