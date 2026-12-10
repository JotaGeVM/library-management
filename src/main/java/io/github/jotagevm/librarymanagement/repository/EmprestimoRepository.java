package io.github.jotagevm.librarymanagement.repository;

import io.github.jotagevm.librarymanagement.model.Emprestimo;
import io.github.jotagevm.librarymanagement.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    List<Emprestimo> findByDetentorAtualId(Long usuarioId);

    List<Emprestimo> findByLivroId(Long livroId);

    List<Emprestimo> findByLivroIdOrderByDataInicioAsc(Long livroId);

    Optional<Emprestimo> findByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    List<Emprestimo> findByStatus(StatusEmprestimo status);
}
