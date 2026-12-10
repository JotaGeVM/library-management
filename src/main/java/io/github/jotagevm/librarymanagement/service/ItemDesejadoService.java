package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.ItemDesejadoRequestDto;
import io.github.jotagevm.librarymanagement.dto.ItemDesejadoResponseDto;
import io.github.jotagevm.librarymanagement.exception.ItemDesejadoNaoEncontradoException;
import io.github.jotagevm.librarymanagement.exception.OperacaoNaoAutorizadaException;
import io.github.jotagevm.librarymanagement.exception.UsuarioNaoEncontradoException;
import io.github.jotagevm.librarymanagement.model.ItemDesejado;
import io.github.jotagevm.librarymanagement.model.Usuario;
import io.github.jotagevm.librarymanagement.repository.ItemDesejadoRepository;
import io.github.jotagevm.librarymanagement.repository.UsuarioRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemDesejadoService {
    private final ItemDesejadoRepository itemDesejadoRepository;
    private final UsuarioRepository usuarioRepository;

    public ItemDesejadoService(ItemDesejadoRepository itemDesejadoRepository, UsuarioRepository usuarioRepository) {
        this.itemDesejadoRepository = itemDesejadoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario resolverUsuarioAutenticado(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário autenticado não encontrado: " + email));
    }

    public ItemDesejadoResponseDto adicionar(ItemDesejadoRequestDto dto, String emailAutenticado) {
        Usuario usuario = resolverUsuarioAutenticado(emailAutenticado);
        ItemDesejado item = new ItemDesejado();
        item.setUsuario(usuario);
        item.setIsbn(dto.getIsbn());
        return converterDto(itemDesejadoRepository.save(item));
    }

    public List<ItemDesejadoResponseDto> listarMeusItens(String emailAutenticado) {
        Usuario usuario = resolverUsuarioAutenticado(emailAutenticado);
        return itemDesejadoRepository.findByUsuarioId(usuario.getId()).stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    public void remover(Long id, String emailAutenticado) {
        Usuario usuario = resolverUsuarioAutenticado(emailAutenticado);
        ItemDesejado item = itemDesejadoRepository.findById(id)
                .orElseThrow(() -> new ItemDesejadoNaoEncontradoException("Item desejado de ID " + id + " não encontrado"));
        if (!item.getUsuario().getId().equals(usuario.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o próprio usuário pode remover um item da sua lista de desejos");
        }
        itemDesejadoRepository.deleteById(id);
    }

    private ItemDesejadoResponseDto converterDto(ItemDesejado item) {
        ItemDesejadoResponseDto dto = new ItemDesejadoResponseDto();
        dto.setId(item.getId());
        dto.setUsuarioId(item.getUsuario().getId());
        dto.setIsbn(item.getIsbn());
        return dto;
    }
}
