package io.github.jotagevm.librarymanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "solicitacoes_recall")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitacaoRecall {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    // Redundante com livro.donoOriginal, mas explícito pra facilitar query.
    @ManyToOne
    @JoinColumn(name = "dono_original_id", nullable = false)
    private Usuario donoOriginal;

    @Column(nullable = false)
    private LocalDateTime prazoResposta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacaoRecall status = StatusSolicitacaoRecall.PENDENTE;
}
