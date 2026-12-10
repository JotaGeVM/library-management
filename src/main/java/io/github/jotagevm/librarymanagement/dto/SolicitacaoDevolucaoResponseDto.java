package io.github.jotagevm.librarymanagement.dto;

import io.github.jotagevm.librarymanagement.model.StatusSolicitacaoDevolucao;
import lombok.Data;

@Data
public class SolicitacaoDevolucaoResponseDto {
    private Long id;
    private LivroResponseDto livro;
    private UsuarioResponseDto detentorAtual;
    private StatusSolicitacaoDevolucao status;
}
