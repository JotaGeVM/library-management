package io.github.jotagevm.librarymanagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ItemDesejadoRequestDto {

    @NotBlank
    private String isbn;
}
