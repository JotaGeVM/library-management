package io.github.jotagevm.librarymanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Rede social V1: upsert automático a cada novo Emprestimo entre detentorAnterior e
 * detentorAtual. usuarioA é sempre o de menor id, usuarioB o de maior id — nunca duplica A-B/B-A.
 */
@Entity
@Table(name = "conexoes", uniqueConstraints = @UniqueConstraint(columnNames = { "usuario_a_id", "usuario_b_id" }))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conexao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_a_id", nullable = false)
    private Usuario usuarioA;

    @ManyToOne
    @JoinColumn(name = "usuario_b_id", nullable = false)
    private Usuario usuarioB;

    @Column(nullable = false)
    private LocalDateTime criadaEm;
}
