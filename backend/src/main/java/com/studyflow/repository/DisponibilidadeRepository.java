package com.studyflow.repository;

import com.studyflow.model.Disponibilidade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DisponibilidadeRepository extends JpaRepository<Disponibilidade, Long> {
    List<Disponibilidade> findByUsuarioIdOrderByDiaSemana(Long usuarioId);
    Optional<Disponibilidade> findByUsuarioIdAndDiaSemana(Long usuarioId, Integer diaSemana);
}
