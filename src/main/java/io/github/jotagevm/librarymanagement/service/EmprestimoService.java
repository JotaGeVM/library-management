package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.EmprestimoRequestDto;
import io.github.jotagevm.librarymanagement.dto.EmprestimoResponseDto;
import io.github.jotagevm.librarymanagement.dto.LivroResponseDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.*;
import io.github.jotagevm.librarymanagement.model.*;
import io.github.jotagevm.librarymanagement.repository.*;

import org.springframework.stereotype.Service;

import java.time.LocalDate;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmprestimoService {
    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;

    public EmprestimoService(EmprestimoRepository emprestimoRepository, LivroRepository livroRepository,
            UsuarioRepository usuarioRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private EmprestimoResponseDto converterDto(Emprestimo emprestimo) {
        EmprestimoResponseDto dto = new EmprestimoResponseDto();
        dto.setId(emprestimo.getId());
        dto.setDataEmprestimo(emprestimo.getDataEmprestimo());
        dto.setDataDevolucaoPrevista(emprestimo.getDataDevolucaoPrevista());
        dto.setDataDevolucaoReal(emprestimo.getDataDevolucaoReal());
        dto.setStatus(emprestimo.getStatus());

        LivroResponseDto livroResponse = new LivroResponseDto();
        livroResponse.setId(emprestimo.getLivro().getId());
        livroResponse.setTitulo(emprestimo.getLivro().getTitulo());
        livroResponse.setAutor(emprestimo.getLivro().getAutor());
        livroResponse.setIsbn(emprestimo.getLivro().getIsbn());
        livroResponse.setAnoPublicacao(emprestimo.getLivro().getAnoPublicacao());
        livroResponse.setGenero(emprestimo.getLivro().getGenero());
        livroResponse.setQuantidadeTotal(emprestimo.getLivro().getQuantidadeTotal());
        livroResponse.setQuantidadeDisponivel(emprestimo.getLivro().getQuantidadeDisponivel());

        UsuarioResponseDto usuarioResponse = new UsuarioResponseDto();
        usuarioResponse.setId(emprestimo.getUsuario().getId());
        usuarioResponse.setNome(emprestimo.getUsuario().getNome());
        usuarioResponse.setEmail(emprestimo.getUsuario().getEmail());
        usuarioResponse.setTelefone(emprestimo.getUsuario().getTelefone());

        dto.setLivro(livroResponse);
        dto.setUsuario(usuarioResponse);

        return dto;
    }

    public List<EmprestimoResponseDto> listarTodos() {
        return emprestimoRepository.findAll().stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    public EmprestimoResponseDto buscarPorId(Long id) {
        return emprestimoRepository.findById(id)
                .map(this::converterDto)
                .orElseThrow(() -> new EmprestimoNaoEncontradoException("Empréstimo de ID " + id + " não encontrado"));
    }

    public EmprestimoResponseDto atualizar(Long id, EmprestimoRequestDto emprestimoAtualizado) {
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new EmprestimoNaoEncontradoException("Empréstimo de ID " + id + " não encontrado"));
        emprestimo.setDataEmprestimo(emprestimoAtualizado.getDataEmprestimo());
        emprestimo.setDataDevolucaoPrevista(emprestimoAtualizado.getDataDevolucaoPrevista());
        emprestimo.setDataDevolucaoReal(emprestimoAtualizado.getDataDevolucaoReal());

        return converterDto(emprestimoRepository.save(emprestimo));
    }

    public void deletar(Long id) {
        emprestimoRepository.deleteById(id);
    }

    public List<Emprestimo> listarPorStatus(StatusEmprestimo status) {
        return emprestimoRepository.findByStatus(status);
    }

    public EmprestimoResponseDto realizarEmprestimo(Long livroId, Long usuarioId) {
        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro de ID " + livroId + " não encontrado"));
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new LivroIndisponivelException("Livro de ID " + livroId + " não está disponível para empréstimo");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário de ID " + usuarioId + " não encontrado"));

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setUsuario(usuario);
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo.setDataDevolucaoPrevista(LocalDate.now().plusDays(7));
        emprestimo.setStatus(StatusEmprestimo.EMPRESTADO);
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);
        livroRepository.save(livro);

        Emprestimo emprestimoSalvo = emprestimoRepository.save(emprestimo);

        return converterDto(emprestimoSalvo);
    }

    public EmprestimoResponseDto devolverEmprestimo(Long emprestimoId) {
        Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
                .orElseThrow(() -> new EmprestimoNaoEncontradoException(
                        "Empréstimo de ID " + emprestimoId + " não encontrado"));
        if (emprestimo.getStatus() != StatusEmprestimo.EMPRESTADO) {
            throw new EmprestimoFinalizadoException("Empréstimo de ID " + emprestimoId + " não está em andamento");
        }
        emprestimo.setDataDevolucaoReal(LocalDate.now());
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        Livro livro = emprestimo.getLivro();
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + 1);
        livroRepository.save(livro);

        Emprestimo emprestimoSalvo = emprestimoRepository.save(emprestimo);

        return converterDto(emprestimoSalvo);
    }
}
