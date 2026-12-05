package com.studyflow.repository;

import com.studyflow.model.Atividade;
import com.studyflow.model.TipoAtividade;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {
    List<Atividade> findByDisciplinaUsuarioIdOrderByPrazoAscIdAsc(Long usuarioId);

    @Query("""
        select a from Atividade a join fetch a.disciplina d
        where d.usuario.id = :usuarioId
        and (:busca is null or lower(a.titulo) like lower(concat('%', :busca, '%'))
             or lower(d.nome) like lower(concat('%', :busca, '%'))
             or lower(a.descricao) like lower(concat('%', :busca, '%')))
        and (:disciplinaId is null or d.id = :disciplinaId)
        and (:tipo is null or a.tipo = :tipo)
        and (:inicio is null or a.prazo >= :inicio)
        and (:fim is null or a.prazo <= :fim)
        and (:situacao = 'TODAS'
             or (:situacao = 'CONCLUIDA' and a.concluida = true)
             or (:situacao = 'PENDENTE' and a.concluida = false)
             or (:situacao = 'ATRASADA' and a.concluida = false and a.prazo < :hoje))
        order by a.prazo asc, a.id asc
        """)
    List<Atividade> consultar(@Param("usuarioId") Long usuarioId, @Param("busca") String busca,
        @Param("disciplinaId") Long disciplinaId, @Param("tipo") TipoAtividade tipo,
        @Param("situacao") String situacao, @Param("inicio") LocalDate inicio,
        @Param("fim") LocalDate fim, @Param("hoje") LocalDate hoje);

    List<Atividade> findByDisciplinaUsuarioIdAndConcluidaFalse(Long usuarioId);
    Optional<Atividade> findByIdAndDisciplinaUsuarioId(Long id, Long usuarioId);
}
