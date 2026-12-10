package io.github.jotagevm.librarymanagement.dto;

import io.github.jotagevm.librarymanagement.model.StatusLivro;
import lombok.Data;

@Data
public class LivroResponseDto {
    private Long id;
    private String titulo;
    private String autor;
    private String isbn;
    private int anoPublicacao;
    private String genero;
    private UsuarioResponseDto donoOriginal;
    private StatusLivro status;
    private int contadorCirculacao;
}
