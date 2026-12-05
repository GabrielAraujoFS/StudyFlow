package com.studyflow.config;

import com.studyflow.model.Perfil;
import com.studyflow.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/**
 * Sessões autenticadas e autorização efetiva conferida no banco.
 * CSRF é obrigatório para qualquer alteração (inclusive login, cadastro e logout).
 */
@Configuration
public class SecurityConfig {
    private final UsuarioRepository usuarios;

    public SecurityConfig(UsuarioRepository usuarios) { this.usuarios = usuarios; }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf
                    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .formLogin(f -> f.disable())
            .httpBasic(b -> b.disable())
            .logout(l -> l.disable())
            .authorizeHttpRequests(a -> a
                .requestMatchers("/api/auth/csrf", "/api/auth/login", "/api/auth/register").permitAll()
                // A sessão pode conter um perfil antigo: consultar o perfil vigente na base.
                .requestMatchers("/api/admin/**").access((authSupplier, context) -> {
                    var auth = authSupplier.get();
                    boolean admin = auth != null && auth.isAuthenticated()
                        && usuarios.findByEmail(auth.getName())
                            .map(u -> u.getPerfil() == Perfil.ADMIN).orElse(false);
                    return new AuthorizationDecision(admin);
                })
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll())
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }
}
