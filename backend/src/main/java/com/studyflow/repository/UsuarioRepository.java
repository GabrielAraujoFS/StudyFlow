package com.studyflow.repository;

import com.studyflow.model.Usuario;
import com.studyflow.model.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByPerfil(Perfil perfil);
}
