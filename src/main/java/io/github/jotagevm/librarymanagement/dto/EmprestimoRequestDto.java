package io.github.jotagevm.librarymanagement.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EmprestimoRequestDto {

    @NotNull
    private LocalDate dataEmprestimo;

    @NotNull
    private LocalDate dataDevolucaoPrevista;

    private LocalDate dataDevolucaoReal;
}
