package io.github.jotagevm.librarymanagement.dto;

import io.github.jotagevm.librarymanagement.model.StatusSolicitacaoRepasse;
import lombok.Data;

@Data
public class SolicitacaoRepasseResponseDto {
    private Long id;
    private Long emprestimoAtivoId;
    private UsuarioResponseDto solicitante;
    private UsuarioResponseDto novoDetentor;
    private StatusSolicitacaoRepasse status;
}
