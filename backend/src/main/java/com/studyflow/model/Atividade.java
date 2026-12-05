package com.studyflow.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "atividade")
@Getter @Setter @NoArgsConstructor
public class Atividade {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "disciplina_id", nullable = false)
    private Disciplina disciplina;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoAtividade tipo;

    @Column(length = 1000)
    private String descricao;

    @Column(nullable = false)
    private LocalDate prazo;

    @Column(name = "tempo_estimado_min", nullable = false)
    private Integer tempoEstimadoMin;

    @Column(nullable = false)
    private Integer dificuldade;

    @Column(nullable = false)
    private boolean concluida = false;

    @OneToMany(mappedBy = "atividade", cascade = CascadeType.REMOVE)
    private List<SessaoEstudo> sessoes = new ArrayList<>();
}
