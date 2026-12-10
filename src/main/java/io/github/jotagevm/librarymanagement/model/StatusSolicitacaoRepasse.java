package io.github.jotagevm.librarymanagement.model;

public enum StatusSolicitacaoRepasse {
    PENDENTE,
    APROVADA,
    REJEITADA,
    // Cancelamento automático (não decisão do aprovador) porque chegou um recall/devolução pro mesmo livro.
    CANCELADA
}
