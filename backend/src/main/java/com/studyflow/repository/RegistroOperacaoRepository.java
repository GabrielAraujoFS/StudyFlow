package com.studyflow.repository;

import com.studyflow.model.RegistroOperacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface RegistroOperacaoRepository extends JpaRepository<RegistroOperacao, Long> {
    @Query("""
        select r from RegistroOperacao r where r.usuario.id = :usuarioId
        and (:busca is null or lower(r.descricao) like lower(concat('%', :busca, '%'))
             or lower(r.entidade) like lower(concat('%', :busca, '%')))
        and (:acao is null or r.acao = :acao)
        and (:inicio is null or r.criadoEm >= :inicio)
        and (:fim is null or r.criadoEm < :fim)
        order by r.criadoEm desc, r.id desc
        """)
    List<RegistroOperacao> consultar(@Param("usuarioId") Long usuarioId,
                                  @Param("busca") String busca, @Param("acao") String acao,
                                  @Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim, Pageable pageable);
}
