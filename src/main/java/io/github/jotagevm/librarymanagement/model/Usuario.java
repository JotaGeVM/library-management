package io.github.jotagevm.librarymanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String cpf;

    @Column(nullable = false, unique = true)
    private String telefone;

    // Nullable: usuários cadastrados pelo admin via POST /usuarios (sem login) não têm senha
    // até se registrarem via /auth/registrar.
    private String senha;

    // Puramente classificatório — sem diferença de regra de negócio/permissão entre os tipos.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoConta tipoConta = TipoConta.PESSOA_FISICA;
}
