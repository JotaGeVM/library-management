package io.github.jotagevm.librarymanagement.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

// Usado só pra criar o primeiro elo da corrente de um livro (emprestimo direto do dono original).
// Repasses adiante na corrente passam por SolicitacaoRepasse, não por aqui.
@Data
public class EmprestimoRequestDto {

    @NotNull
    private Long livroId;

    @NotNull
    private Long novoDetentorId;

    // Opcional, definido por quem cria esse elo específico.
    private LocalDate prazoDevolucao;
}
