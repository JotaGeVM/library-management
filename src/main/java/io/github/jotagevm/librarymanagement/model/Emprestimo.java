package io.github.jotagevm.librarymanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

/**
 * Um elo da corrente de posse de um livro. A corrente completa de um livro é todo Emprestimo
 * daquele livro_id, ordenado por dataInicio; o elo ativo é o único com status=ATIVO.
 */
@Entity
@Table(name = "emprestimos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Emprestimo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    // Nullable só no primeiro elo de cada livro (implicitamente livro.donoOriginal nesse caso).
    @ManyToOne
    @JoinColumn(name = "detentor_anterior_id")
    private Usuario detentorAnterior;

    @ManyToOne
    @JoinColumn(name = "detentor_atual_id", nullable = false)
    private Usuario detentorAtual;

    @Column(nullable = false)
    private LocalDate dataInicio;

    // Opcional, definido por quem cria esse elo específico — não precisa ser o dono original.
    private LocalDate prazoDevolucao;

    private LocalDate dataFimReal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusEmprestimo status;
}
