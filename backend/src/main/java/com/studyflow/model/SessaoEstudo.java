package com.studyflow.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "sessao_estudo")
@Getter @Setter @NoArgsConstructor
public class SessaoEstudo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "atividade_id", nullable = false)
    private Atividade atividade;

    @Column(name = "data_estudo", nullable = false)
    private LocalDate dataEstudo;

    @Column(name = "minutos_planejados", nullable = false)
    private Integer minutosPlanejados;

    @Column(name = "minutos_realizados", nullable = false)
    private Integer minutosRealizados = 0;

    @Column(nullable = false)
    private boolean concluida = false;
}
