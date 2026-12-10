package io.github.jotagevm.librarymanagement.dto;

import java.time.LocalDate;

import io.github.jotagevm.librarymanagement.model.StatusEmprestimo;
import lombok.Data;

@Data
public class EmprestimoResponseDto {
    private Long id;
    private LivroResponseDto livro;
    private UsuarioResponseDto detentorAnterior;
    private UsuarioResponseDto detentorAtual;
    private LocalDate dataInicio;
    private LocalDate prazoDevolucao;
    private LocalDate dataFimReal;
    private StatusEmprestimo status;
    // Derivado, nunca persistido: status=ATIVO e prazoDevolucao no passado.
    private boolean atrasado;
}
