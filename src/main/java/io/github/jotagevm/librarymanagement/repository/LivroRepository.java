package io.github.jotagevm.librarymanagement.repository;

import io.github.jotagevm.librarymanagement.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long> {
    Optional<Livro> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    List<Livro> findByDonoOriginalId(Long usuarioId);
}
