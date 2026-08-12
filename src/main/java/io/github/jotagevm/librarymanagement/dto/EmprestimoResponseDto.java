package io.github.jotagevm.librarymanagement.dto;

import java.time.LocalDate;

import io.github.jotagevm.librarymanagement.model.StatusEmprestimo;
import lombok.Data;

@Data
public class EmprestimoResponseDto {
    private Long id;
    private LivroResponseDto livro;
    private UsuarioResponseDto usuario;
    private LocalDate dataEmprestimo;
    private LocalDate dataDevolucaoPrevista;
    private LocalDate dataDevolucaoReal;
    private StatusEmprestimo status;
}
