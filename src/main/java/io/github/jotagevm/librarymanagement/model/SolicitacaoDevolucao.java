package io.github.jotagevm.librarymanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Devolução voluntária iniciada pelo detentor atual (lado oposto do SolicitacaoRecall, que é
 * iniciado pelo dono). Só vale depois do dono original aceitar.
 */
@Entity
@Table(name = "solicitacoes_devolucao")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitacaoDevolucao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    // Quem está pedindo pra devolver: detentorAtual do elo ATIVO do livro no momento da criação.
    @ManyToOne
    @JoinColumn(name = "detentor_atual_id", nullable = false)
    private Usuario detentorAtual;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacaoDevolucao status = StatusSolicitacaoDevolucao.PENDENTE;
}
