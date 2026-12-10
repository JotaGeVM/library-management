package io.github.jotagevm.librarymanagement.repository;

import io.github.jotagevm.librarymanagement.model.SolicitacaoRecall;
import io.github.jotagevm.librarymanagement.model.StatusSolicitacaoRecall;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SolicitacaoRecallRepository extends JpaRepository<SolicitacaoRecall, Long> {
    Optional<SolicitacaoRecall> findByLivroIdAndStatus(Long livroId, StatusSolicitacaoRecall status);

    // Usado por EmprestimoService.temRecallVencidoPendente: existe recall pendente e vencido
    // pro livro cujo elo ATIVO tem o usuário dado como detentor atual.
    @org.springframework.data.jpa.repository.Query("""
            SELECT r FROM SolicitacaoRecall r
            WHERE r.status = io.github.jotagevm.librarymanagement.model.StatusSolicitacaoRecall.PENDENTE
            AND r.prazoResposta < :agora
            AND EXISTS (
                SELECT e FROM Emprestimo e
                WHERE e.livro = r.livro
                AND e.status = io.github.jotagevm.librarymanagement.model.StatusEmprestimo.ATIVO
                AND e.detentorAtual.id = :usuarioId
            )
            """)
    List<SolicitacaoRecall> findRecallsVencidosPendentesContraUsuario(Long usuarioId, LocalDateTime agora);
}
