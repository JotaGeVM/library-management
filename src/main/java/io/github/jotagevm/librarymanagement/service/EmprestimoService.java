package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.EmprestimoRequestDto;
import io.github.jotagevm.librarymanagement.dto.EmprestimoResponseDto;
import io.github.jotagevm.librarymanagement.dto.LivroResponseDTO;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.*;
import io.github.jotagevm.librarymanagement.model.*;
import io.github.jotagevm.librarymanagement.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

    public List<EmprestimoResponseDto> listarTodos() {
        List<Emprestimo> emprestimos = emprestimoRepository.findAll();
        List<EmprestimoResponseDto> resultado = new ArrayList<>();

        for (Emprestimo emprestimo : emprestimos) {
            EmprestimoResponseDto responseDTO = new EmprestimoResponseDto();
            responseDTO.setId(emprestimo.getId());
            responseDTO.setDataEmprestimo(emprestimo.getDataEmprestimo());
            responseDTO.setDataDevolucaoPrevista(emprestimo.getDataDevolucaoPrevista());
            responseDTO.setDataDevolucaoReal(emprestimo.getDataDevolucaoReal());
            responseDTO.setStatus(emprestimo.getStatus());

            LivroResponseDTO livroResponse = new LivroResponseDTO();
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

            responseDTO.setLivro(livroResponse);
            responseDTO.setUsuario(usuarioResponse);

            resultado.add(responseDTO);
        }
        return resultado;
    }

    public EmprestimoResponseDto buscarPorId(Long id) {
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new EmprestimoNaoEncontradoException("Empréstimo de ID " + id + " não encontrado"));
        EmprestimoResponseDto responseDto = new EmprestimoResponseDto();

        responseDto.setId(emprestimo.getId());
        responseDto.setDataEmprestimo(emprestimo.getDataEmprestimo());
        responseDto.setDataDevolucaoPrevista(emprestimo.getDataDevolucaoPrevista());
        responseDto.setDataDevolucaoReal(emprestimo.getDataDevolucaoReal());
        responseDto.setStatus(emprestimo.getStatus());

        LivroResponseDTO livroResponse = new LivroResponseDTO();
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

        responseDto.setLivro(livroResponse);
        responseDto.setUsuario(usuarioResponse);

        return responseDto;
    }

    public EmprestimoResponseDto atualizar(Long id, EmprestimoRequestDto emprestimoAtualizado) {
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new EmprestimoNaoEncontradoException("Empréstimo de ID " + id + " não encontrado"));
        emprestimo.setDataEmprestimo(emprestimoAtualizado.getDataEmprestimo());
        emprestimo.setDataDevolucaoPrevista(emprestimoAtualizado.getDataDevolucaoPrevista());
        emprestimo.setDataDevolucaoReal(emprestimoAtualizado.getDataDevolucaoReal());

        Emprestimo emprestimoSalvo = emprestimoRepository.save(emprestimo);

        EmprestimoResponseDto responseDto = new EmprestimoResponseDto();
        responseDto.setId(emprestimoSalvo.getId());
        responseDto.setDataEmprestimo(emprestimoSalvo.getDataEmprestimo());
        responseDto.setDataDevolucaoPrevista(emprestimoSalvo.getDataDevolucaoPrevista());
        responseDto.setDataDevolucaoReal(emprestimoSalvo.getDataDevolucaoReal());
        responseDto.setStatus(emprestimoSalvo.getStatus());

        LivroResponseDTO livroResponse = new LivroResponseDTO();
        livroResponse.setId(emprestimoSalvo.getLivro().getId());
        livroResponse.setTitulo(emprestimoSalvo.getLivro().getTitulo());
        livroResponse.setAutor(emprestimoSalvo.getLivro().getAutor());
        livroResponse.setIsbn(emprestimoSalvo.getLivro().getIsbn());
        livroResponse.setAnoPublicacao(emprestimoSalvo.getLivro().getAnoPublicacao());
        livroResponse.setGenero(emprestimoSalvo.getLivro().getGenero());
        livroResponse.setQuantidadeTotal(emprestimoSalvo.getLivro().getQuantidadeTotal());
        livroResponse.setQuantidadeDisponivel(emprestimoSalvo.getLivro().getQuantidadeDisponivel());

        UsuarioResponseDto usuarioResponse = new UsuarioResponseDto();
        usuarioResponse.setId(emprestimoSalvo.getUsuario().getId());
        usuarioResponse.setNome(emprestimoSalvo.getUsuario().getNome());
        usuarioResponse.setEmail(emprestimoSalvo.getUsuario().getEmail());
        usuarioResponse.setTelefone(emprestimoSalvo.getUsuario().getTelefone());

        responseDto.setLivro(livroResponse);
        responseDto.setUsuario(usuarioResponse);

        return responseDto;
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

        EmprestimoResponseDto responseDto = new EmprestimoResponseDto();
        responseDto.setId(emprestimoSalvo.getId());
        responseDto.setDataEmprestimo(emprestimoSalvo.getDataEmprestimo());
        responseDto.setDataDevolucaoPrevista(emprestimoSalvo.getDataDevolucaoPrevista());
        responseDto.setDataDevolucaoReal(emprestimoSalvo.getDataDevolucaoReal());
        responseDto.setStatus(emprestimoSalvo.getStatus());

        LivroResponseDTO livroResponse = new LivroResponseDTO();
        livroResponse.setId(emprestimoSalvo.getLivro().getId());
        livroResponse.setTitulo(emprestimoSalvo.getLivro().getTitulo());
        livroResponse.setAutor(emprestimoSalvo.getLivro().getAutor());
        livroResponse.setIsbn(emprestimoSalvo.getLivro().getIsbn());
        livroResponse.setAnoPublicacao(emprestimoSalvo.getLivro().getAnoPublicacao());
        livroResponse.setGenero(emprestimoSalvo.getLivro().getGenero());
        livroResponse.setQuantidadeTotal(emprestimoSalvo.getLivro().getQuantidadeTotal());
        livroResponse.setQuantidadeDisponivel(emprestimoSalvo.getLivro().getQuantidadeDisponivel());

        UsuarioResponseDto usuarioResponse = new UsuarioResponseDto();
        usuarioResponse.setId(emprestimoSalvo.getUsuario().getId());
        usuarioResponse.setNome(emprestimoSalvo.getUsuario().getNome());
        usuarioResponse.setEmail(emprestimoSalvo.getUsuario().getEmail());
        usuarioResponse.setTelefone(emprestimoSalvo.getUsuario().getTelefone());

        responseDto.setLivro(livroResponse);
        responseDto.setUsuario(usuarioResponse);

        return responseDto;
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

        EmprestimoResponseDto responseDto = new EmprestimoResponseDto();
        responseDto.setId(emprestimoSalvo.getId());
        responseDto.setDataEmprestimo(emprestimoSalvo.getDataEmprestimo());
        responseDto.setDataDevolucaoPrevista(emprestimoSalvo.getDataDevolucaoPrevista());
        responseDto.setDataDevolucaoReal(emprestimoSalvo.getDataDevolucaoReal());
        responseDto.setStatus(emprestimoSalvo.getStatus());

        LivroResponseDTO livroResponse = new LivroResponseDTO();
        livroResponse.setId(emprestimoSalvo.getLivro().getId());
        livroResponse.setTitulo(emprestimoSalvo.getLivro().getTitulo());
        livroResponse.setAutor(emprestimoSalvo.getLivro().getAutor());
        livroResponse.setIsbn(emprestimoSalvo.getLivro().getIsbn());
        livroResponse.setAnoPublicacao(emprestimoSalvo.getLivro().getAnoPublicacao());
        livroResponse.setGenero(emprestimoSalvo.getLivro().getGenero());
        livroResponse.setQuantidadeTotal(emprestimoSalvo.getLivro().getQuantidadeTotal());
        livroResponse.setQuantidadeDisponivel(emprestimoSalvo.getLivro().getQuantidadeDisponivel());

        UsuarioResponseDto usuarioResponse = new UsuarioResponseDto();
        usuarioResponse.setId(emprestimoSalvo.getUsuario().getId());
        usuarioResponse.setNome(emprestimoSalvo.getUsuario().getNome());
        usuarioResponse.setEmail(emprestimoSalvo.getUsuario().getEmail());
        usuarioResponse.setTelefone(emprestimoSalvo.getUsuario().getTelefone());

        responseDto.setLivro(livroResponse);
        responseDto.setUsuario(usuarioResponse);

        return responseDto;
    }
}
