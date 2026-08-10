package io.github.jotagevm.librarymanagement.exception;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErroResposta {
    int status;
    String mensagem;
    LocalDateTime timestamp;
}
