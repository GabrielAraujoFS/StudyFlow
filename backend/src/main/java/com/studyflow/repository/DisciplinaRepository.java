package com.studyflow.repository;

import com.studyflow.model.Disciplina;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DisciplinaRepository extends JpaRepository<Disciplina, Long> {
    List<Disciplina> findByUsuarioIdOrderByNome(Long usuarioId);
    Optional<Disciplina> findByIdAndUsuarioId(Long id, Long usuarioId);
    boolean existsByUsuarioIdAndNomeIgnoreCase(Long usuarioId, String nome);
}
