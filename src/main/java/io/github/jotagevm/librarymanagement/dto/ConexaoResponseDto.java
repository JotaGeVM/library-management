package io.github.jotagevm.librarymanagement.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ConexaoResponseDto {
    private Long id;
    private UsuarioResponseDto usuarioA;
    private UsuarioResponseDto usuarioB;
    private LocalDateTime criadaEm;
}
