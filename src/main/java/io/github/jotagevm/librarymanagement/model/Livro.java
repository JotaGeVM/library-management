package io.github.jotagevm.librarymanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Cada linha é um exemplar físico único pertencente a um usuário — não mais "N cópias de um
 * título". Uma pessoa pode ter várias linhas com o mesmo ISBN (edições diferentes ou duplicatas).
 */
@Entity
@Table(name = "livros")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String autor;

    @Column(nullable = false)
    private String isbn;

    @Column(nullable = false)
    private int anoPublicacao;

    @Column(nullable = false)
    private String genero;

    // Imutável após a criação: quem cadastrou esse exemplar físico específico.
    @ManyToOne
    @JoinColumn(name = "dono_original_id", nullable = false, updatable = false)
    private Usuario donoOriginal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusLivro status = StatusLivro.DISPONIVEL;

    // Incrementado a cada novo Emprestimo desse livro; resetado a 0 quando o recall é atendido.
    @Column(nullable = false)
    private int contadorCirculacao = 0;
}
