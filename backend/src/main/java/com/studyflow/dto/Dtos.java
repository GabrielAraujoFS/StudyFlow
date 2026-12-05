package com.studyflow.dto;

import com.studyflow.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Objetos de entrada/saída da API (validações com mensagens em português). */
public final class Dtos {
    private Dtos() {}

    // ---------- Autenticação / usuários ----------
    public record RegistroRequest(
            @NotBlank(message = "Informe o nome.")
            @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.") String nome,
            @NotBlank(message = "Informe o e-mail.")
            @Email(message = "Informe um e-mail válido.")
            @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.") String email,
            @NotBlank(message = "Informe a senha.")
            @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres.") String senha) {}

    public record LoginRequest(
            @NotBlank(message = "Informe o e-mail.") @Email(message = "Informe um e-mail válido.") String email,
            @NotBlank(message = "Informe a senha.") String senha) {}

    public record PerfilRequest(@NotNull(message = "Informe o perfil.") Perfil perfil) {}

    public record UsuarioResponse(Long id, String nome, String email, Perfil perfil, LocalDateTime criadoEm) {
        public static UsuarioResponse de(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(), u.getCriadoEm());
        }
    }

    // ---------- Disciplinas ----------
    public record DisciplinaRequest(
            @NotBlank(message = "Informe o nome da disciplina.")
            @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.") String nome,
            @NotNull(message = "Informe a dificuldade (1 a 5).")
            @Min(value = 1, message = "A dificuldade deve ser de 1 a 5.")
            @Max(value = 5, message = "A dificuldade deve ser de 1 a 5.") Integer dificuldade,
            @NotNull(message = "Informe o desempenho atual (0 a 10).")
            @DecimalMin(value = "0.0", message = "O desempenho deve estar entre 0 e 10.")
            @DecimalMax(value = "10.0", message = "O desempenho deve estar entre 0 e 10.") Double desempenho) {}

    public record DisciplinaResponse(Long id, String nome, Integer dificuldade, Double desempenho) {
        public static DisciplinaResponse de(Disciplina d) {
            return new DisciplinaResponse(d.getId(), d.getNome(), d.getDificuldade(), d.getDesempenho());
        }
    }

    // ---------- Atividades ----------
    public record AtividadeRequest(
            @NotNull(message = "Selecione a disciplina.") Long disciplinaId,
            @NotBlank(message = "Informe o título da atividade.")
            @Size(max = 150, message = "O título deve ter no máximo 150 caracteres.") String titulo,
            @NotNull(message = "Selecione o tipo da atividade.") TipoAtividade tipo,
            @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.") String descricao,
            @NotNull(message = "Informe o prazo.") LocalDate prazo,
            @NotNull(message = "Informe o tempo estimado em minutos.")
            @Min(value = 15, message = "O tempo estimado deve ser de pelo menos 15 minutos.")
            @Max(value = 6000, message = "O tempo estimado deve ser de no máximo 6000 minutos.") Integer tempoEstimadoMin,
            @NotNull(message = "Informe a dificuldade (1 a 5).")
            @Min(value = 1, message = "A dificuldade deve ser de 1 a 5.")
            @Max(value = 5, message = "A dificuldade deve ser de 1 a 5.") Integer dificuldade) {}

    public record AtividadeResponse(Long id, Long disciplinaId, String disciplinaNome, String titulo,
                                    TipoAtividade tipo, String descricao, LocalDate prazo,
                                    Integer tempoEstimadoMin, Integer dificuldade, boolean concluida) {
        public static AtividadeResponse de(Atividade a) {
            return new AtividadeResponse(a.getId(), a.getDisciplina().getId(), a.getDisciplina().getNome(),
                    a.getTitulo(), a.getTipo(), a.getDescricao(), a.getPrazo(),
                    a.getTempoEstimadoMin(), a.getDificuldade(), a.isConcluida());
        }
    }

    // ---------- Relatórios / dashboard / histórico ----------
    public record ResumoDisciplina(Long id, String nome, int total, int concluidas, int minutosRealizados) {}
    public record ResumoTipo(TipoAtividade tipo, int total) {}
    public record TempoDia(LocalDate data, int minutosRealizados) {}
    public record RelatorioResponse(int totalAtividades, int concluidas, int pendentes, int atrasadas,
                                    int totalSessoes, int sessoesConcluidas, int minutosPlanejados,
                                    int minutosRealizados, List<ResumoDisciplina> disciplinas,
                                    List<ResumoTipo> tipos, List<TempoDia> ultimosSeteDias,
                                    List<AtividadeResponse> atividades, List<SessaoResponse> sessoes) {}

    public record HistoricoResponse(Long id, String acao, String entidade, Long registroId,
                                    String descricao, LocalDateTime criadoEm) {
        public static HistoricoResponse de(RegistroOperacao log) {
            return new HistoricoResponse(log.getId(), log.getAcao(), log.getEntidade(),
                    log.getRegistroId(), log.getDescricao(), log.getCriadoEm());
        }
    }

    // ---------- Disponibilidade ----------
    public record DisponibilidadeItem(
            @NotNull(message = "Informe o dia da semana.")
            @Min(value = 1, message = "Dia da semana inválido.")
            @Max(value = 7, message = "Dia da semana inválido.") Integer diaSemana,
            @NotNull(message = "Informe os minutos disponíveis.")
            @Min(value = 0, message = "Os minutos disponíveis não podem ser negativos.")
            @Max(value = 1440, message = "Um dia tem no máximo 1440 minutos.") Integer minutosDisponiveis) {}

    public record DisponibilidadeRequest(
            @NotEmpty(message = "Informe a disponibilidade dos dias.") List<@NotNull(message = "Não envie dias vazios.") @Valid DisponibilidadeItem> itens) {}

    // ---------- Planejamento ----------
    public record PrioridadeResponse(Long atividadeId, String titulo, String disciplina, LocalDate prazo,
                                     long diasRestantes, double score, String motivo) {}

    public record SessaoResponse(Long id, Long atividadeId, String atividadeTitulo, String disciplinaNome,
                                 LocalDate dataEstudo, Integer minutosPlanejados, Integer minutosRealizados,
                                 boolean concluida) {
        public static SessaoResponse de(SessaoEstudo s) {
            return new SessaoResponse(s.getId(), s.getAtividade().getId(), s.getAtividade().getTitulo(),
                    s.getAtividade().getDisciplina().getNome(), s.getDataEstudo(),
                    s.getMinutosPlanejados(), s.getMinutosRealizados(), s.isConcluida());
        }
    }

    public record PlanejamentoResponse(List<SessaoResponse> sessoes, List<String> avisos) {}

    public record ConcluirSessaoRequest(
            @Min(value = 0, message = "Os minutos realizados não podem ser negativos.")
            @Max(value = 1440, message = "Os minutos realizados devem ser de no máximo 1440.") Integer minutosRealizados) {}

    public record ProgressoDisciplina(String disciplina, int totalAtividades, int concluidas, int percentual) {}

    public record ProgressoResponse(int totalAtividades, int atividadesConcluidas, int percentualAtividades,
                                    int totalSessoes, int sessoesConcluidas,
                                    int minutosPlanejados, int minutosRealizados,
                                    List<ProgressoDisciplina> disciplinas) {}
}
