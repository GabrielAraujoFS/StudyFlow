package com.studyflow.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "disciplina")
@Getter @Setter @NoArgsConstructor
public class Disciplina {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 100)
    private String nome;

    /** 1 (fácil) a 5 (muito difícil) */
    @Column(nullable = false)
    private Integer dificuldade;

    /** Média/nota atual na disciplina, de 0 a 10 */
    @Column(nullable = false)
    private Double desempenho;

    @OneToMany(mappedBy = "disciplina", cascade = CascadeType.REMOVE)
    private List<Atividade> atividades = new ArrayList<>();
}
