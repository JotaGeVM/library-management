package io.github.jotagevm.librarymanagement.dto;

import lombok.Data;

@Data
public class LivroResponseDto {
    private Long id;
    private String titulo;
    private String autor;
    private String isbn;
    private int anoPublicacao;
    private String genero;
    private int quantidadeTotal;
    private int quantidadeDisponivel;
}
