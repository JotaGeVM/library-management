package io.github.jotagevm.librarymanagement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SolicitacaoDevolucaoRequestDto {

    @NotNull
    private Long livroId;
}
