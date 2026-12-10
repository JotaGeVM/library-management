package io.github.jotagevm.librarymanagement.repository;

import io.github.jotagevm.librarymanagement.model.ItemDesejado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemDesejadoRepository extends JpaRepository<ItemDesejado, Long> {
    List<ItemDesejado> findByUsuarioId(Long usuarioId);

    List<ItemDesejado> findByIsbn(String isbn);
}
