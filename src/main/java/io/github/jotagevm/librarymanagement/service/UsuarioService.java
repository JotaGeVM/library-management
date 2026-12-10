package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.UsuarioPublicoResponseDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioRequestDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.OperacaoNaoAutorizadaException;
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

    private UsuarioPublicoResponseDto converterDtoPublico(Usuario usuario) {
        UsuarioPublicoResponseDto dto = new UsuarioPublicoResponseDto();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        return dto;
    }

    // Diretório público pra funções da rede (ex: autocomplete ao criar um repasse): nunca
    // email/telefone/cpf de terceiros, só o necessário pra identificar a pessoa.
    public List<UsuarioPublicoResponseDto> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::converterDtoPublico)
                .collect(Collectors.toList());
    }

    public UsuarioPublicoResponseDto buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .map(this::converterDtoPublico)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário de ID " + id + " não encontrado"));
    }

    // Dados completos, só sobre o próprio usuário autenticado.
    public UsuarioResponseDto buscarMeuPerfil(String emailAutenticado) {
        return usuarioRepository.findByEmail(emailAutenticado)
                .map(this::converterDto)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(
                        "Usuário autenticado não encontrado: " + emailAutenticado));
    }

    // Sem conceito de admin nesse domínio: só o próprio dono do cadastro pode editar/apagar.
    private void autorizarDonoDoProprioCadastro(Usuario usuario, String emailAutenticado) {
        if (!usuario.getEmail().equals(emailAutenticado)) {
            throw new OperacaoNaoAutorizadaException("Só o próprio usuário pode alterar o seu cadastro");
        }
    }

    public UsuarioResponseDto atualizar(Long id, UsuarioRequestDto usuarioAtualizado, String emailAutenticado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário de ID " + id + " não encontrado"));
        autorizarDonoDoProprioCadastro(usuario, emailAutenticado);

        preencherCampos(usuario, usuarioAtualizado);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        return converterDto(usuarioSalvo);
    }

    public void deletar(Long id, String emailAutenticado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário de ID " + id + " não encontrado"));
        autorizarDonoDoProprioCadastro(usuario, emailAutenticado);

        usuarioRepository.deleteById(id);
    }
}
