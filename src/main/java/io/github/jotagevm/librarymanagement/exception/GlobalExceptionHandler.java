package io.github.jotagevm.librarymanagement.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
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

    @ExceptionHandler(OperacaoNaoAutorizadaException.class)
    public ResponseEntity<ErroResposta> handleOperacaoNaoAutorizadaException(OperacaoNaoAutorizadaException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN.value())
                .body(new ErroResposta(HttpStatus.FORBIDDEN.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(RecallVencidoPendenteException.class)
    public ResponseEntity<ErroResposta> handleRecallVencidoPendenteException(RecallVencidoPendenteException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT.value())
                .body(new ErroResposta(HttpStatus.CONFLICT.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(SolicitacaoRepasseNaoEncontradaException.class)
    public ResponseEntity<ErroResposta> handleSolicitacaoRepasseNaoEncontradaException(
            SolicitacaoRepasseNaoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value())
                .body(new ErroResposta(HttpStatus.NOT_FOUND.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(SolicitacaoRecallNaoEncontradaException.class)
    public ResponseEntity<ErroResposta> handleSolicitacaoRecallNaoEncontradaException(
            SolicitacaoRecallNaoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value())
                .body(new ErroResposta(HttpStatus.NOT_FOUND.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(SolicitacaoJaProcessadaException.class)
    public ResponseEntity<ErroResposta> handleSolicitacaoJaProcessadaException(SolicitacaoJaProcessadaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT.value())
                .body(new ErroResposta(HttpStatus.CONFLICT.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(SolicitacaoDevolucaoNaoEncontradaException.class)
    public ResponseEntity<ErroResposta> handleSolicitacaoDevolucaoNaoEncontradaException(
            SolicitacaoDevolucaoNaoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value())
                .body(new ErroResposta(HttpStatus.NOT_FOUND.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(SolicitacaoConflitanteException.class)
    public ResponseEntity<ErroResposta> handleSolicitacaoConflitanteException(SolicitacaoConflitanteException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT.value())
                .body(new ErroResposta(HttpStatus.CONFLICT.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(ItemDesejadoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> handleItemDesejadoNaoEncontradoException(ItemDesejadoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value())
                .body(new ErroResposta(HttpStatus.NOT_FOUND.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErroResposta> handleCredenciaisInvalidasException(CredenciaisInvalidasException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED.value())
                .body(new ErroResposta(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        for (var erro : ex.getBindingResult().getFieldErrors()) {
            erros.put(erro.getField(), erro.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erros);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> handleMensagemInvalida(HttpMessageNotReadableException ex) {
        ErroResposta erro = new ErroResposta(
                HttpStatus.BAD_REQUEST.value(),
                "JSON inválido ou mal formatado. Verifique os dados enviados.",
                LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST.value())
                .body(erro);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResposta> handleIntegridadeDados(DataIntegrityViolationException ex) {
        ErroResposta erro = new ErroResposta(
                HttpStatus.CONFLICT.value(),
                "Já existe um registro com um desses dados únicos (CPF, email ou ISBN já cadastrado).",
                LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }
}
