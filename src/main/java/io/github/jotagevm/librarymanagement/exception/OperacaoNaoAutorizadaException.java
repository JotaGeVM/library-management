package io.github.jotagevm.librarymanagement.exception;

public class OperacaoNaoAutorizadaException extends RuntimeException {
    public OperacaoNaoAutorizadaException(String mensagem) {
        super(mensagem);
    }
}
