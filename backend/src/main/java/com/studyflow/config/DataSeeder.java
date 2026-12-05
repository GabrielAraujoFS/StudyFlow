package com.studyflow.config;

import com.studyflow.model.*;
import com.studyflow.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Cria um administrador e um aluno de demonstração na primeira execução. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final DisciplinaRepository disciplinas;
    private final AtividadeRepository atividades;
    private final DisponibilidadeRepository disponibilidades;
    private final PasswordEncoder encoder;
    private final boolean seedDemo;

    public DataSeeder(UsuarioRepository usuarios, DisciplinaRepository disciplinas, AtividadeRepository atividades,
                      DisponibilidadeRepository disponibilidades, PasswordEncoder encoder,
                      @Value("${studyflow.seed-demo:false}") boolean seedDemo) {
        this.usuarios = usuarios; this.disciplinas = disciplinas; this.atividades = atividades;
        this.disponibilidades = disponibilidades; this.encoder = encoder; this.seedDemo = seedDemo;
    }

    @Override
    public void run(String... args) {
        if (!seedDemo) return;
        criarUsuario("Administrador", "admin@studyflow.com", "admin123", Perfil.ADMIN);
        if (usuarios.existsByEmail("aluno@studyflow.com")) return;
        Usuario aluno = criarUsuario("Aluno Demonstração", "aluno@studyflow.com", "aluno123", Perfil.ESTUDANTE);

        Disciplina calc = disciplina(aluno, "Cálculo I", 5, 5.5);
        Disciplina eng = disciplina(aluno, "Engenharia de Software", 3, 8.0);
        Disciplina bd = disciplina(aluno, "Banco de Dados", 4, 6.5);

        LocalDate hoje = LocalDate.now();
        atividade(calc, "Prova de Limites e Derivadas", TipoAtividade.PROVA, hoje.plusDays(5), 300, 5);
        atividade(eng, "Entrega do Projeto StudyFlow", TipoAtividade.TRABALHO, hoje.plusDays(9), 360, 3);
        atividade(bd, "Lista de exercícios de SQL", TipoAtividade.TAREFA, hoje.plusDays(3), 120, 3);
        atividade(bd, "Prova de Modelagem", TipoAtividade.PROVA, hoje.plusDays(14), 240, 4);

        int[] minutos = {120, 120, 90, 120, 60, 180, 0}; // seg..dom
        for (int i = 0; i < 7; i++) {
            Disponibilidade d = new Disponibilidade();
            d.setUsuario(aluno); d.setDiaSemana(i + 1); d.setMinutosDisponiveis(minutos[i]);
            disponibilidades.save(d);
        }
    }

    private Usuario criarUsuario(String nome, String email, String senha, Perfil perfil) {
        return usuarios.findByEmail(email).orElseGet(() -> {
            Usuario u = new Usuario();
            u.setNome(nome); u.setEmail(email); u.setSenhaHash(encoder.encode(senha)); u.setPerfil(perfil);
            return usuarios.save(u);
        });
    }

    private Disciplina disciplina(Usuario u, String nome, int dificuldade, double desempenho) {
        Disciplina d = new Disciplina();
        d.setUsuario(u); d.setNome(nome); d.setDificuldade(dificuldade); d.setDesempenho(desempenho);
        return disciplinas.save(d);
    }

    private void atividade(Disciplina d, String titulo, TipoAtividade tipo, LocalDate prazo, int tempo, int dif) {
        Atividade a = new Atividade();
        a.setDisciplina(d); a.setTitulo(titulo); a.setTipo(tipo); a.setPrazo(prazo);
        a.setTempoEstimadoMin(tempo); a.setDificuldade(dif);
        atividades.save(a);
    }
}
