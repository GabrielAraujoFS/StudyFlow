package com.studyflow.controller;

import com.studyflow.config.UsuarioAtual;
import com.studyflow.dto.Dtos.*;
import com.studyflow.exception.CredenciaisInvalidasException;
import com.studyflow.exception.RegraNegocioException;
import com.studyflow.model.Perfil;
import com.studyflow.model.Usuario;
import com.studyflow.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** UC01 (cadastro) e UC02 (login) — RF01 e RF02. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final UsuarioAtual usuarioAtual;
    private final SecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();

    public AuthController(UsuarioRepository usuarios, PasswordEncoder encoder, UsuarioAtual usuarioAtual) {
        this.usuarios = usuarios; this.encoder = encoder; this.usuarioAtual = usuarioAtual;
    }

    /** Fornece um token novo por requisição. O navegador o envia no header X-XSRF-TOKEN. */
    @GetMapping("/csrf")
    public Map<String, String> csrf(@RequestAttribute("_csrf") CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest r) {
        String email = r.email().trim().toLowerCase();
        if (usuarios.existsByEmail(email)) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este e-mail.");
        }
        Usuario u = new Usuario();
        u.setNome(r.nome().trim());
        u.setEmail(email);
        u.setSenhaHash(encoder.encode(r.senha()));
        u.setPerfil(Perfil.ESTUDANTE); // cadastro público sempre cria ESTUDANTE
        return UsuarioResponse.de(usuarios.save(u));
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest r, HttpServletRequest req, HttpServletResponse res) {
        Usuario u = usuarios.findByEmail(r.email().trim().toLowerCase())
                .filter(x -> encoder.matches(r.senha(), x.getSenhaHash()))
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail ou senha incorretos."));

        if (req.getSession(false) != null) req.changeSessionId(); // evita fixação de sessão
        var auth = new UsernamePasswordAuthenticationToken(u.getEmail(), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + u.getPerfil().name())));
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        SecurityContextHolder.setContext(ctx);
        contextRepository.saveContext(ctx, req, res);
        return UsuarioResponse.de(u);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
        SecurityContextHolder.clearContext();
    }

    @GetMapping("/me")
    public UsuarioResponse me() {
        return UsuarioResponse.de(usuarioAtual.get());
    }
}
