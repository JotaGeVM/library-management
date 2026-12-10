package io.github.jotagevm.librarymanagement.repository;

import io.github.jotagevm.librarymanagement.model.Conexao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConexaoRepository extends JpaRepository<Conexao, Long> {
    Optional<Conexao> findByUsuarioAIdAndUsuarioBId(Long usuarioAId, Long usuarioBId);

    List<Conexao> findByUsuarioAIdOrUsuarioBId(Long usuarioAId, Long usuarioBId);
}
