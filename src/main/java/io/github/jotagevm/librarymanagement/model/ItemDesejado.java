package io.github.jotagevm.librarymanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "itens_desejados")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemDesejado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Chave de busca de match: não é FK pra Livro, a pessoa pode querer um ISBN que ninguém oferece ainda.
    @Column(nullable = false)
    private String isbn;
}
