package com.studyflow.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "disponibilidade")
@Getter @Setter @NoArgsConstructor
public class Disponibilidade {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /** 1 = segunda ... 7 = domingo (padrão ISO / DayOfWeek) */
    @Column(name = "dia_semana", nullable = false)
    private Integer diaSemana;

    @Column(name = "minutos_disponiveis", nullable = false)
    private Integer minutosDisponiveis;
}
