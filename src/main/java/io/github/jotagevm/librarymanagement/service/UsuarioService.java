package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.UsuarioRequestDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.UsuarioNaoEncontradoException;
import io.github.jotagevm.librarymanagement.model.Usuario;
import io.github.jotagevm.librarymanagement.repository.UsuarioRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    private void preencherCampos(Usuario usuario, UsuarioRequestDto dto) {
        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setCpf(dto.getCpf());
        usuario.setTelefone(dto.getTelefone());
    }

    private Usuario converterEntidade(UsuarioRequestDto dto) {
        Usuario usuario = new Usuario();
        preencherCampos(usuario, dto);
        return usuario;
    }

    private UsuarioResponseDto converterDto(Usuario usuario) {
        UsuarioResponseDto dto = new UsuarioResponseDto();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        dto.setCpf(usuario.getCpf());
        dto.setTelefone(usuario.getTelefone());
        dto.setTipoConta(usuario.getTipoConta());
        return dto;
    }

    public UsuarioResponseDto salvar(UsuarioRequestDto dto) {
        Usuario usuario = usuarioRepository.save(converterEntidade(dto));
        return converterDto(usuario);
    }

    public List<UsuarioResponseDto> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    public UsuarioResponseDto buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .map(this::converterDto)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário de ID " + id + " não encontrado"));
    }

    public UsuarioResponseDto atualizar(Long id, UsuarioRequestDto usuarioAtualizado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário de ID " + id + " não encontrado"));
        preencherCampos(usuario, usuarioAtualizado);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        return converterDto(usuarioSalvo);
    }

    public void deletar(Long id) {
        usuarioRepository.deleteById(id);
    }
}
