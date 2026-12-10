package io.github.jotagevm.librarymanagement.dto;

import lombok.Data;

@Data
public class ItemDesejadoResponseDto {
    private Long id;
    private Long usuarioId;
    private String isbn;
}
