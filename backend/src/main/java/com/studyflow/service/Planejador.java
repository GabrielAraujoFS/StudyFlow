package com.studyflow.service;

import java.time.LocalDate;
import java.util.*;

/**
 * Componente de priorização e distribuição do tempo (módulo "inteligente" do StudyFlow).
 * Classe pura (sem Spring/JPA) para facilitar os testes automatizados.
 *
 * PRIORIDADE (0 a 100) = 100 * (0,40*urgência + 0,25*dificuldade + 0,20*necessidade + 0,15*carga)
 *   urgência     = 1 se atrasada/vence hoje; cai linearmente até 0 em 30 dias
 *   dificuldade  = dificuldade da atividade / 5
 *   necessidade  = (10 - desempenho na disciplina) / 10
 *   carga        = min(tempo estimado / 600 min, 1)   -> atividades longas começam antes
 *
 * DISTRIBUIÇÃO: percorre as atividades da maior para a menor prioridade e aloca o tempo nos
 * dias mais próximos, respeitando a disponibilidade diária do estudante. Sessões de até 120 min
 * (no dia do prazo usa todo o tempo livre) e mínimo de 15 min.
 */
public final class Planejador {
    private Planejador() {}

    public static final int SESSAO_MAXIMA_MIN = 120;
    public static final int BLOCO_MINIMO_MIN = 15;
    public static final double PESO_URGENCIA = 0.40, PESO_DIFICULDADE = 0.25,
            PESO_NECESSIDADE = 0.20, PESO_CARGA = 0.15;

    public record Item(Long atividadeId, int restanteMin, LocalDate prazo) {}
    public record Bloco(Long atividadeId, LocalDate data, int minutos) {}
    public record Resultado(List<Bloco> blocos, Map<Long, Integer> naoAlocado) {}

    public static double calcularScore(long diasRestantes, int dificuldade, double desempenho, int tempoEstimadoMin) {
        double urgencia = diasRestantes <= 0 ? 1.0 : Math.max(0.0, 1.0 - diasRestantes / 30.0);
        double dif = Math.min(Math.max(dificuldade, 1), 5) / 5.0;
        double necessidade = (10.0 - Math.min(Math.max(desempenho, 0.0), 10.0)) / 10.0;
        double carga = Math.min(tempoEstimadoMin / 600.0, 1.0);
        double score = 100.0 * (PESO_URGENCIA * urgencia + PESO_DIFICULDADE * dif
                + PESO_NECESSIDADE * necessidade + PESO_CARGA * carga);
        return Math.round(score * 10.0) / 10.0;
    }

    /**
     * @param itens         atividades já ordenadas da maior para a menor prioridade
     * @param capacidade    minutos disponíveis por dia da semana (1=segunda ... 7=domingo)
     * @param jaUsado       minutos já ocupados por data (sessões já concluídas)
     */
    public static Resultado distribuir(List<Item> itens, LocalDate hoje,
                                       Map<Integer, Integer> capacidade, Map<LocalDate, Integer> jaUsado) {
        Map<LocalDate, Integer> usado = new HashMap<>(jaUsado);
        List<Bloco> blocos = new ArrayList<>();
        Map<Long, Integer> naoAlocado = new LinkedHashMap<>();

        for (Item item : itens) {
            int restante = item.restanteMin();
            LocalDate fim = item.prazo().isBefore(hoje) ? hoje : item.prazo(); // atrasada: tenta hoje
            for (LocalDate dia = hoje; !dia.isAfter(fim) && restante > 0; dia = dia.plusDays(1)) {
                int livre = capacidade.getOrDefault(dia.getDayOfWeek().getValue(), 0) - usado.getOrDefault(dia, 0);
                if (livre <= 0) continue;
                int limite = dia.equals(fim) ? livre : Math.min(livre, SESSAO_MAXIMA_MIN);
                int minutos = Math.min(limite, restante);
                if (minutos < BLOCO_MINIMO_MIN && minutos < restante) continue; // evita sessões muito curtas
                blocos.add(new Bloco(item.atividadeId(), dia, minutos));
                usado.merge(dia, minutos, Integer::sum);
                restante -= minutos;
            }
            if (restante > 0) naoAlocado.put(item.atividadeId(), restante);
        }
        return new Resultado(blocos, naoAlocado);
    }
}
