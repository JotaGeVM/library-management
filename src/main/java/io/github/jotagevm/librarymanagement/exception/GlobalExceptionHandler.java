package io.github.jotagevm.librarymanagement.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(LivroNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> handleLivroNaoEncontradoException(LivroNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value())
                .body(new ErroResposta(HttpStatus.NOT_FOUND.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(LivroIndisponivelException.class)
    public ResponseEntity<ErroResposta> handleLivroIndisponivelException(LivroIndisponivelException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT.value())
                .body(new ErroResposta(HttpStatus.CONFLICT.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> handleUsuarioNaoEncontradoException(UsuarioNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value())
                .body(new ErroResposta(HttpStatus.NOT_FOUND.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(EmprestimoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> handleEmprestimoNaoEncontradoException(EmprestimoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value())
                .body(new ErroResposta(HttpStatus.NOT_FOUND.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(EmprestimoFinalizadoException.class)
    public ResponseEntity<ErroResposta> handleEmprestimoFinalizadoException(EmprestimoFinalizadoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT.value())
                .body(new ErroResposta(HttpStatus.CONFLICT.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> handleValidationException(MethodArgumentNotValidException ex) {
        String mensagens = "";
        for (var error : ex.getBindingResult().getFieldErrors()) {
            mensagens += error.getField() + ": " + error.getDefaultMessage() + "; ";
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST.value())
                .body(new ErroResposta(HttpStatus.BAD_REQUEST.value(), mensagens, LocalDateTime.now()));
    }

}
