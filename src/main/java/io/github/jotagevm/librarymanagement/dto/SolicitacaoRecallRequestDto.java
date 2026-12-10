package io.github.jotagevm.librarymanagement.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SolicitacaoRecallRequestDto {

    @NotNull
    private Long livroId;

    @NotNull
    private LocalDateTime prazoResposta;
}
