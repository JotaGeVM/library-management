package io.github.jotagevm.librarymanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "solicitacoes_repasse")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitacaoRepasse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "emprestimo_ativo_id", nullable = false)
    private Emprestimo emprestimoAtivo;

    // = detentor atual do emprestimoAtivo, quem quer repassar.
    @ManyToOne
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Usuario solicitante;

    @ManyToOne
    @JoinColumn(name = "novo_detentor_id", nullable = false)
    private Usuario novoDetentor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacaoRepasse status = StatusSolicitacaoRepasse.PENDENTE;
}
