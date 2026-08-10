package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.UsuarioRequestDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.UsuarioNaoEncontradoException;
import io.github.jotagevm.librarymanagement.model.Usuario;
import io.github.jotagevm.librarymanagement.repository.UsuarioRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioResponseDto salvar(UsuarioRequestDto usuarioDto) {
        Usuario usuario = new Usuario();
        usuario.setNome(usuarioDto.getNome());
        usuario.setEmail(usuarioDto.getEmail());
        usuario.setCpf(usuarioDto.getCpf());
        usuario.setTelefone(usuarioDto.getTelefone());

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        UsuarioResponseDto responseDTO = new UsuarioResponseDto();
        responseDTO.setId(usuarioSalvo.getId());
        responseDTO.setNome(usuarioSalvo.getNome());
        responseDTO.setEmail(usuarioSalvo.getEmail());
        responseDTO.setCpf(usuarioSalvo.getCpf());
        responseDTO.setTelefone(usuarioSalvo.getTelefone());

        return responseDTO;
    }

    public List<UsuarioResponseDto> listarTodos() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<UsuarioResponseDto> resultado = new ArrayList<>();

        for (Usuario usuario : usuarios) {
            UsuarioResponseDto responseDTO = new UsuarioResponseDto();
            responseDTO.setId(usuario.getId());
            responseDTO.setNome(usuario.getNome());
            responseDTO.setEmail(usuario.getEmail());
            responseDTO.setCpf(usuario.getCpf());
            responseDTO.setTelefone(usuario.getTelefone());
            resultado.add(responseDTO);
        }
        return resultado;
    }

    public UsuarioResponseDto buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário de ID " + id + " não encontrado"));
        UsuarioResponseDto responseDTO = new UsuarioResponseDto();

        responseDTO.setId(usuario.getId());
        responseDTO.setNome(usuario.getNome());
        responseDTO.setEmail(usuario.getEmail());
        responseDTO.setCpf(usuario.getCpf());
        responseDTO.setTelefone(usuario.getTelefone());

        return responseDTO;
    }

    public UsuarioResponseDto atualizar(Long id, UsuarioRequestDto usuarioAtualizado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário de ID " + id + " não encontrado"));
        usuario.setNome(usuarioAtualizado.getNome());
        usuario.setEmail(usuarioAtualizado.getEmail());
        usuario.setCpf(usuarioAtualizado.getCpf());
        usuario.setTelefone(usuarioAtualizado.getTelefone());

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        UsuarioResponseDto responseDTO = new UsuarioResponseDto();
        responseDTO.setId(usuarioSalvo.getId());
        responseDTO.setNome(usuarioSalvo.getNome());
        responseDTO.setEmail(usuarioSalvo.getEmail());
        responseDTO.setCpf(usuarioSalvo.getCpf());
        responseDTO.setTelefone(usuarioSalvo.getTelefone());

        return responseDTO;
    }

    public void deletar(Long id) {
        usuarioRepository.deleteById(id);
    }
}
