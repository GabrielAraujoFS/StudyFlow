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
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Sprint 09: cadastro, autenticação e encerramento da sessão. */
class AutenticacaoSprint09Test {
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final AuthController controller = new AuthController(usuarios, encoder, mock(UsuarioAtual.class));

    @Test
    void cadastroNormalizaEmailEUsaPerfilEstudante() {
        when(encoder.encode("senhaSegura")).thenReturn("hash-bcrypt");
        when(usuarios.save(any(Usuario.class))).thenAnswer(c -> {
            Usuario u = c.getArgument(0); u.setId(4L); return u;
        });
        UsuarioResponse r = controller.registrar(new RegistroRequest(" Ana ", " Ana@EXEMPLO.com ", "senhaSegura"));
        assertEquals("Ana", r.nome());
        assertEquals("ana@exemplo.com", r.email());
        assertEquals(Perfil.ESTUDANTE, r.perfil());
        verify(encoder).encode("senhaSegura");
        verify(usuarios).existsByEmail("ana@exemplo.com");
    }

    @Test
    void emailDuplicadoNaoCriaConta() {
        when(usuarios.existsByEmail("aluno@exemplo.com")).thenReturn(true);
        assertThrows(RegraNegocioException.class,
                () -> controller.registrar(new RegistroRequest("Aluno", "aluno@exemplo.com", "123456")));
        verify(usuarios, never()).save(any());
    }

    @Test
    void senhaIncorretaNaoAutentica() {
        Usuario u = new Usuario(); u.setEmail("aluno@exemplo.com"); u.setSenhaHash("hash");
        when(usuarios.findByEmail("aluno@exemplo.com")).thenReturn(Optional.of(u));
        when(encoder.matches("errada", "hash")).thenReturn(false);
        assertThrows(CredenciaisInvalidasException.class,
                () -> controller.login(new LoginRequest("aluno@exemplo.com", "errada"),
                        mock(HttpServletRequest.class), mock(HttpServletResponse.class)));
    }

    @Test
    void logoutInvalidaSessaoExistente() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpSession sessao = mock(HttpSession.class);
        when(req.getSession(false)).thenReturn(sessao);
        controller.logout(req);
        verify(sessao).invalidate();
    }
}
