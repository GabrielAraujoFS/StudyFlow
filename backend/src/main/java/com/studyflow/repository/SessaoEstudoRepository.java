package com.studyflow.repository;

import com.studyflow.model.SessaoEstudo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SessaoEstudoRepository extends JpaRepository<SessaoEstudo, Long> {
    List<SessaoEstudo> findByAtividadeDisciplinaUsuarioIdOrderByDataEstudoAscIdAsc(Long usuarioId);
    List<SessaoEstudo> findByAtividadeId(Long atividadeId);
    Optional<SessaoEstudo> findByIdAndAtividadeDisciplinaUsuarioId(Long id, Long usuarioId);
    void deleteByAtividadeDisciplinaUsuarioIdAndConcluidaFalse(Long usuarioId);
    void deleteByAtividadeIdAndConcluidaFalse(Long atividadeId);
}
