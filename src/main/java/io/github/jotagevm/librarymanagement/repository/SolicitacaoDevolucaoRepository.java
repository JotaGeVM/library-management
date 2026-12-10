package io.github.jotagevm.librarymanagement.repository;

import io.github.jotagevm.librarymanagement.model.SolicitacaoDevolucao;
import io.github.jotagevm.librarymanagement.model.StatusSolicitacaoDevolucao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SolicitacaoDevolucaoRepository extends JpaRepository<SolicitacaoDevolucao, Long> {
    Optional<SolicitacaoDevolucao> findByLivroIdAndStatus(Long livroId, StatusSolicitacaoDevolucao status);
}
