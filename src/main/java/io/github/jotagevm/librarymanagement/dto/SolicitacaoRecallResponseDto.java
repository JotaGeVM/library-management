package io.github.jotagevm.librarymanagement.dto;

import java.time.LocalDateTime;

import io.github.jotagevm.librarymanagement.model.StatusSolicitacaoRecall;
import lombok.Data;

@Data
public class SolicitacaoRecallResponseDto {
    private Long id;
    private LivroResponseDto livro;
    private UsuarioResponseDto donoOriginal;
    private LocalDateTime prazoResposta;
    private StatusSolicitacaoRecall status;
}
