package com.studyflow.controller;

import com.studyflow.config.UsuarioAtual;
import com.studyflow.dto.Dtos.*;
import com.studyflow.exception.RecursoNaoEncontradoException;
import com.studyflow.exception.RegraNegocioException;
import com.studyflow.model.Usuario;
import com.studyflow.model.Perfil;
import com.studyflow.repository.UsuarioRepository;
import com.studyflow.service.AuditoriaService;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Controle de perfis: área restrita ao perfil ADMIN (configurado em SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UsuarioRepository usuarios;
    private final UsuarioAtual usuarioAtual;
    private final AuditoriaService auditoria;

    public AdminController(UsuarioRepository usuarios, UsuarioAtual usuarioAtual, AuditoriaService auditoria) {
        this.usuarios = usuarios; this.usuarioAtual = usuarioAtual; this.auditoria = auditoria;
    }

    @GetMapping("/usuarios")
    public List<UsuarioResponse> listar() {
        return usuarios.findAll().stream().map(UsuarioResponse::de).toList();
    }

    @PatchMapping("/usuarios/{id}/perfil")
    @Transactional
    public UsuarioResponse alterarPerfil(@PathVariable Long id, @Valid @RequestBody PerfilRequest r) {
        if (usuarioAtual.get().getId().equals(id)) {
            throw new RegraNegocioException("Você não pode alterar o seu próprio perfil.");
        }
        Usuario u = usuarios.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
        if (u.getPerfil() == Perfil.ADMIN && r.perfil() != Perfil.ADMIN
                && usuarios.countByPerfil(Perfil.ADMIN) <= 1) {
            throw new RegraNegocioException("O sistema deve manter pelo menos um administrador ativo.");
        }
        u.setPerfil(r.perfil());
        usuarios.save(u);
        auditoria.registrar(usuarioAtual.get().getId(), "EDITAR", "USUARIO", id,
                "Alterou perfil do usuário " + u.getNome() + " para " + u.getPerfil());
        return UsuarioResponse.de(u);
    }
}
