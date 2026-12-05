package com.studyflow.config;

import com.studyflow.exception.CredenciaisInvalidasException;
import com.studyflow.model.Usuario;
import com.studyflow.repository.UsuarioRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Obtém o usuário logado (RNF03: cada usuário só acessa os próprios dados). */
@Component
public class UsuarioAtual {
    private final UsuarioRepository repo;

    public UsuarioAtual(UsuarioRepository repo) { this.repo = repo; }

    public Usuario get() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new CredenciaisInvalidasException("Faça login para continuar.");
        return repo.findByEmail(auth.getName())
                .orElseThrow(() -> new CredenciaisInvalidasException("Sessão inválida. Faça login novamente."));
    }
}
