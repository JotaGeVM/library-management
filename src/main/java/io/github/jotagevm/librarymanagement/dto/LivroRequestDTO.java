package io.github.jotagevm.librarymanagement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import lombok.Data;

@Data
public class LivroRequestDto {

    @NotBlank
    private String titulo;

    @NotBlank
    private String autor;

    @NotBlank
    private String isbn;

    @Positive
    private int anoPublicacao;

    @NotBlank
    private String genero;

    @Positive
    private int quantidadeTotal;

    @Min(0)
    private int quantidadeDisponivel;
}
