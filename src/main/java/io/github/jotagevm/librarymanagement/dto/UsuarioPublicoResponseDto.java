package io.github.jotagevm.librarymanagement.dto;

import lombok.Data;

// Dados públicos de outro usuário (ex: autocomplete ao criar um repasse): nunca email/telefone/cpf.
@Data
public class UsuarioPublicoResponseDto {
    private Long id;
    private String nome;
}
