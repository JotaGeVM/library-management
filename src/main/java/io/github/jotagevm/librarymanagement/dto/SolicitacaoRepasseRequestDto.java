package io.github.jotagevm.librarymanagement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SolicitacaoRepasseRequestDto {

    @NotNull
    private Long emprestimoAtivoId;

    @NotNull
    private Long novoDetentorId;
}
