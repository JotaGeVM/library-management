package io.github.jotagevm.librarymanagement.repository;

import io.github.jotagevm.librarymanagement.model.SolicitacaoRepasse;
import io.github.jotagevm.librarymanagement.model.StatusSolicitacaoRepasse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SolicitacaoRepasseRepository extends JpaRepository<SolicitacaoRepasse, Long> {
    Optional<SolicitacaoRepasse> findByEmprestimoAtivoIdAndStatus(Long emprestimoAtivoId,
            StatusSolicitacaoRepasse status);

    List<SolicitacaoRepasse> findByEmprestimoAtivo_Livro_IdAndStatus(Long livroId, StatusSolicitacaoRepasse status);
}
