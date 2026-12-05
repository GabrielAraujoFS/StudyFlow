package com.studyflow.service;

import com.studyflow.dto.Dtos.*;
import com.studyflow.exception.RecursoNaoEncontradoException;
import com.studyflow.exception.RegraNegocioException;
import com.studyflow.model.*;
import com.studyflow.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Módulo 2 (Sprint 05): prioridade, planejamento, conclusão de sessões, progresso e recomendações. */
@Service
public class PlanejamentoService {
    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM");

    private final AtividadeRepository atividades;
    private final DisponibilidadeRepository disponibilidades;
    private final SessaoEstudoRepository sessoes;
    private final DisciplinaRepository disciplinas;
    private final AuditoriaService auditoria;

    public PlanejamentoService(AtividadeRepository atividades, DisponibilidadeRepository disponibilidades,
                               SessaoEstudoRepository sessoes, DisciplinaRepository disciplinas,
                               AuditoriaService auditoria) {
        this.atividades = atividades; this.disponibilidades = disponibilidades;
        this.sessoes = sessoes; this.disciplinas = disciplinas; this.auditoria = auditoria;
    }

    // ---------- RF08: prioridades ----------
    @Transactional(readOnly = true)
    public List<PrioridadeResponse> prioridades(Long usuarioId) {
        LocalDate hoje = LocalDate.now();
        return atividades.findByDisciplinaUsuarioIdAndConcluidaFalse(usuarioId).stream()
                .map(a -> {
                    long dias = ChronoUnit.DAYS.between(hoje, a.getPrazo());
                    double score = Planejador.calcularScore(dias, a.getDificuldade(),
                            a.getDisciplina().getDesempenho(), a.getTempoEstimadoMin());
                    return new PrioridadeResponse(a.getId(), a.getTitulo(), a.getDisciplina().getNome(),
                            a.getPrazo(), dias, score, motivo(dias, a));
                })
                .sorted(Comparator.comparingDouble(PrioridadeResponse::score).reversed()
                        .thenComparing(PrioridadeResponse::prazo))
                .toList();
    }

    private String motivo(long dias, Atividade a) {
        List<String> m = new ArrayList<>();
        if (dias < 0) m.add("atrasada");
        else if (dias <= 3) m.add("prazo próximo");
        if (a.getDisciplina().getDesempenho() < 6.0) m.add("desempenho baixo na disciplina");
        if (a.getDificuldade() >= 4) m.add("alta dificuldade");
        if (a.getTempoEstimadoMin() >= 300) m.add("exige muito tempo");
        return m.isEmpty() ? "prioridade equilibrada" : String.join(", ", m);
    }

    // ---------- RF09: gerar planejamento ----------
    @Transactional
    public PlanejamentoResponse gerar(Long usuarioId) {
        LocalDate hoje = LocalDate.now();
        Map<Integer, Integer> capacidade = disponibilidades.findByUsuarioIdOrderByDiaSemana(usuarioId).stream()
                .collect(Collectors.toMap(Disponibilidade::getDiaSemana, Disponibilidade::getMinutosDisponiveis));
        if (capacidade.values().stream().mapToInt(Integer::intValue).sum() == 0) {
            throw new RegraNegocioException("Informe sua disponibilidade semanal antes de gerar o planejamento.");
        }
        List<PrioridadeResponse> ranking = prioridades(usuarioId);
        if (ranking.isEmpty()) {
            throw new RegraNegocioException("Não há atividades pendentes para planejar. Cadastre uma atividade primeiro.");
        }

        sessoes.deleteByAtividadeDisciplinaUsuarioIdAndConcluidaFalse(usuarioId); // refaz só o que está pendente
        sessoes.flush();

        Map<LocalDate, Integer> usado = new HashMap<>();
        Map<Long, Integer> realizado = new HashMap<>();
        for (SessaoEstudo s : sessoes.findByAtividadeDisciplinaUsuarioIdOrderByDataEstudoAscIdAsc(usuarioId)) {
            usado.merge(s.getDataEstudo(), s.getMinutosRealizados(), Integer::sum);
            realizado.merge(s.getAtividade().getId(), s.getMinutosRealizados(), Integer::sum);
        }

        Map<Long, Atividade> porId = atividades.findByDisciplinaUsuarioIdAndConcluidaFalse(usuarioId).stream()
                .collect(Collectors.toMap(Atividade::getId, Function.identity()));
        List<Planejador.Item> itens = ranking.stream().map(r -> {
            Atividade a = porId.get(r.atividadeId());
            int restante = Math.max(0, a.getTempoEstimadoMin() - realizado.getOrDefault(a.getId(), 0));
            return new Planejador.Item(a.getId(), restante, a.getPrazo());
        }).toList();

        Planejador.Resultado res = Planejador.distribuir(itens, hoje, capacidade, usado);
        for (Planejador.Bloco b : res.blocos()) {
            SessaoEstudo s = new SessaoEstudo();
            s.setAtividade(porId.get(b.atividadeId()));
            s.setDataEstudo(b.data());
            s.setMinutosPlanejados(b.minutos());
            sessoes.save(s);
        }

        List<String> avisos = new ArrayList<>();
        res.naoAlocado().forEach((id, falta) -> {
            Atividade a = porId.get(id);
            avisos.add("«" + a.getTitulo() + "»: faltam " + falta + " min que não couberam até o prazo ("
                    + a.getPrazo().format(BR) + "). Aumente sua disponibilidade ou ajuste o prazo.");
        });
        auditoria.registrar(usuarioId, "GERAR", "PLANEJAMENTO", null, "Gerou cronograma de estudos");
        return new PlanejamentoResponse(listar(usuarioId), avisos);
    }

    // ---------- UC08: consultar planejamento ----------
    @Transactional(readOnly = true)
    public List<SessaoResponse> listar(Long usuarioId) {
        return sessoes.findByAtividadeDisciplinaUsuarioIdOrderByDataEstudoAscIdAsc(usuarioId)
                .stream().map(SessaoResponse::de).toList();
    }

    // ---------- RF10: concluir sessão ----------
    @Transactional
    public SessaoResponse concluirSessao(Long usuarioId, Long sessaoId, Integer minutosRealizados) {
        SessaoEstudo s = sessoes.findByIdAndAtividadeDisciplinaUsuarioId(sessaoId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sessão de estudo não encontrada."));
        if (s.isConcluida()) throw new RegraNegocioException("Esta sessão já foi concluída.");
        s.setConcluida(true);
        s.setMinutosRealizados(minutosRealizados != null ? minutosRealizados : s.getMinutosPlanejados());
        sessoes.save(s);

        // Regra: ao acumular o tempo estimado, a atividade é concluída automaticamente
        Atividade a = s.getAtividade();
        int total = sessoes.findByAtividadeId(a.getId()).stream()
                .filter(SessaoEstudo::isConcluida).mapToInt(SessaoEstudo::getMinutosRealizados).sum();
        if (total >= a.getTempoEstimadoMin()) {
            a.setConcluida(true);
            atividades.save(a);
            sessoes.deleteByAtividadeIdAndConcluidaFalse(a.getId());
            auditoria.registrar(usuarioId, "CONCLUIR", "ATIVIDADE", a.getId(),
                    "Concluiu automaticamente atividade: " + a.getTitulo());
        }
        auditoria.registrar(usuarioId, "CONCLUIR", "SESSAO", s.getId(),
                "Concluiu sessão de estudo: " + a.getTitulo() + " (" + s.getMinutosRealizados() + " min)");
        return SessaoResponse.de(s);
    }

    // ---------- RF11: progresso ----------
    @Transactional(readOnly = true)
    public ProgressoResponse progresso(Long usuarioId) {
        List<Atividade> todas = atividades.findByDisciplinaUsuarioIdOrderByPrazoAscIdAsc(usuarioId);
        List<SessaoEstudo> ses = sessoes.findByAtividadeDisciplinaUsuarioIdOrderByDataEstudoAscIdAsc(usuarioId);
        int concl = (int) todas.stream().filter(Atividade::isConcluida).count();

        List<ProgressoDisciplina> porDisciplina = disciplinas.findByUsuarioIdOrderByNome(usuarioId).stream().map(d -> {
            List<Atividade> doDisc = todas.stream().filter(a -> a.getDisciplina().getId().equals(d.getId())).toList();
            int c = (int) doDisc.stream().filter(Atividade::isConcluida).count();
            return new ProgressoDisciplina(d.getNome(), doDisc.size(), c, percentual(c, doDisc.size()));
        }).toList();

        return new ProgressoResponse(todas.size(), concl, percentual(concl, todas.size()),
                ses.size(), (int) ses.stream().filter(SessaoEstudo::isConcluida).count(),
                ses.stream().mapToInt(SessaoEstudo::getMinutosPlanejados).sum(),
                ses.stream().filter(SessaoEstudo::isConcluida).mapToInt(SessaoEstudo::getMinutosRealizados).sum(),
                porDisciplina);
    }

    private int percentual(int parte, int total) {
        return total == 0 ? 0 : (int) Math.round(100.0 * parte / total);
    }

    // ---------- RF12: recomendações ----------
    @Transactional(readOnly = true)
    public List<String> recomendacoes(Long usuarioId) {
        LocalDate hoje = LocalDate.now();
        List<String> rec = new ArrayList<>();

        boolean semDisponibilidade = disponibilidades.findByUsuarioIdOrderByDiaSemana(usuarioId).stream()
                .mapToInt(Disponibilidade::getMinutosDisponiveis).sum() == 0;
        if (semDisponibilidade) rec.add("Informe seu tempo disponível por dia para que o planejamento possa ser gerado.");

        List<PrioridadeResponse> ranking = prioridades(usuarioId);
        if (ranking.isEmpty()) {
            rec.add("Você não tem atividades pendentes. Cadastre novas provas ou trabalhos para planejar seus estudos.");
        } else {
            PrioridadeResponse topo = ranking.get(0);
            rec.add("Comece por «" + topo.titulo() + "» (" + topo.disciplina() + "): é a maior prioridade agora, com "
                    + topo.score() + " pontos (" + topo.motivo() + ").");
            ranking.stream().filter(r -> r.diasRestantes() < 0).forEach(r -> rec.add(
                    "«" + r.titulo() + "» está atrasada desde " + r.prazo().format(BR) + ". Resolva-a o quanto antes."));
        }

        disciplinas.findByUsuarioIdOrderByNome(usuarioId).stream()
                .filter(d -> d.getDesempenho() < 6.0)
                .forEach(d -> rec.add("Seu desempenho em " + d.getNome() + " (" + d.getDesempenho()
                        + ") está abaixo de 6,0: reserve mais sessões de revisão."));

        Map<Long, Integer> planejadoPorAtividade = new HashMap<>();
        sessoes.findByAtividadeDisciplinaUsuarioIdOrderByDataEstudoAscIdAsc(usuarioId)
                .forEach(s -> planejadoPorAtividade.merge(s.getAtividade().getId(), s.getMinutosPlanejados(), Integer::sum));
        ranking.stream().filter(r -> r.diasRestantes() >= 0 && r.diasRestantes() <= 3
                && planejadoPorAtividade.getOrDefault(r.atividadeId(), 0) == 0).forEach(r -> rec.add(
                "«" + r.titulo() + "» vence em " + r.diasRestantes() + " dia(s) e ainda não tem sessões planejadas. Gere o planejamento."));
        return rec;
    }
}
