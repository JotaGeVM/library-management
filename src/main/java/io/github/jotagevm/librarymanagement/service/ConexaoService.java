package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.ConexaoResponseDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.model.Conexao;
import io.github.jotagevm.librarymanagement.model.Usuario;
import io.github.jotagevm.librarymanagement.repository.ConexaoRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConexaoService {
    private final ConexaoRepository conexaoRepository;

    public ConexaoService(ConexaoRepository conexaoRepository) {
        this.conexaoRepository = conexaoRepository;
    }

    /**
     * Upsert automático: usuarioA é sempre o de menor id, usuarioB o de maior id, pra nunca
     * duplicar A-B/B-A. Não faz nada se a conexão já existir ou se forem a mesma pessoa.
     */
    public void upsertConexao(Usuario usuario1, Usuario usuario2) {
        if (usuario1.getId().equals(usuario2.getId())) {
            return;
        }
        Usuario menor = usuario1.getId() < usuario2.getId() ? usuario1 : usuario2;
        Usuario maior = usuario1.getId() < usuario2.getId() ? usuario2 : usuario1;

        if (conexaoRepository.findByUsuarioAIdAndUsuarioBId(menor.getId(), maior.getId()).isPresent()) {
            return;
        }

        Conexao conexao = new Conexao();
        conexao.setUsuarioA(menor);
        conexao.setUsuarioB(maior);
        conexao.setCriadaEm(LocalDateTime.now());
        conexaoRepository.save(conexao);
    }

    public List<ConexaoResponseDto> listarConexoesDoUsuario(Long usuarioId) {
        return conexaoRepository.findByUsuarioAIdOrUsuarioBId(usuarioId, usuarioId).stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    private ConexaoResponseDto converterDto(Conexao conexao) {
        ConexaoResponseDto dto = new ConexaoResponseDto();
        dto.setId(conexao.getId());
        dto.setUsuarioA(converterUsuarioDto(conexao.getUsuarioA()));
        dto.setUsuarioB(converterUsuarioDto(conexao.getUsuarioB()));
        dto.setCriadaEm(conexao.getCriadaEm());
        return dto;
    }

    private UsuarioResponseDto converterUsuarioDto(Usuario usuario) {
        UsuarioResponseDto dto = new UsuarioResponseDto();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        dto.setTelefone(usuario.getTelefone());
        dto.setTipoConta(usuario.getTipoConta());
        return dto;
    }
}
