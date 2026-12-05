package com.studyflow.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/** Histórico permanente das operações principais, separado por proprietário. */
@Entity
@Table(name = "registro_operacao", indexes = @Index(name = "idx_log_usuario_data", columnList = "usuario_id,criado_em"))
@Getter @Setter @NoArgsConstructor
public class RegistroOperacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 40)
    private String acao;

    @Column(nullable = false, length = 40)
    private String entidade;

    @Column(name = "registro_id")
    private Long registroId;

    @Column(nullable = false, length = 300)
    private String descricao;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();
}
