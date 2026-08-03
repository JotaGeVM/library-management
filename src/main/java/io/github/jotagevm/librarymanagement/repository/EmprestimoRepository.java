package io.github.jotagevm.librarymanagement.repository;

import io.github.jotagevm.librarymanagement.model.Emprestimo;
import io.github.jotagevm.librarymanagement.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    List<Emprestimo> findByUsuarioId(Long usuarioId);

    List<Emprestimo> findByLivroId(Long livroId);

    List<Emprestimo> findByStatus(StatusEmprestimo status);
}
