package io.github.jotagevm.librarymanagement.exception;

// Já existe uma solicitação pendente do outro tipo (repasse x devolução) pro mesmo livro.
public class SolicitacaoConflitanteException extends RuntimeException {
    public SolicitacaoConflitanteException(String mensagem) {
        super(mensagem);
    }
}
