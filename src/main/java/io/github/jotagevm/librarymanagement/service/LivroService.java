package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.LivroRequestDTO;
import io.github.jotagevm.librarymanagement.dto.LivroResponseDTO;
import io.github.jotagevm.librarymanagement.exception.LivroNaoEncontradoException;
import io.github.jotagevm.librarymanagement.model.Livro;
import io.github.jotagevm.librarymanagement.repository.LivroRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LivroService {
    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    public LivroResponseDTO salvar(LivroRequestDTO livroDto) {
        Livro livro = new Livro();
        livro.setTitulo(livroDto.getTitulo());
        livro.setAutor(livroDto.getAutor());
        livro.setIsbn(livroDto.getIsbn());
        livro.setAnoPublicacao(livroDto.getAnoPublicacao());
        livro.setGenero(livroDto.getGenero());
        livro.setQuantidadeTotal(livroDto.getQuantidadeTotal());
        livro.setQuantidadeDisponivel(livroDto.getQuantidadeDisponivel());

        Livro livroSalvo = livroRepository.save(livro);

        LivroResponseDTO responseDto = new LivroResponseDTO();
        responseDto.setId(livroSalvo.getId());
        responseDto.setTitulo(livroSalvo.getTitulo());
        responseDto.setAutor(livroSalvo.getAutor());
        responseDto.setIsbn(livroSalvo.getIsbn());
        responseDto.setAnoPublicacao(livroSalvo.getAnoPublicacao());
        responseDto.setGenero(livroSalvo.getGenero());
        responseDto.setQuantidadeTotal(livroSalvo.getQuantidadeTotal());
        responseDto.setQuantidadeDisponivel(livroSalvo.getQuantidadeDisponivel());

        return responseDto;
    }

    public List<LivroResponseDTO> listarTodos() {
        List<Livro> livros = livroRepository.findAll();
        List<LivroResponseDTO> resultado = new ArrayList<>();

        for (Livro livro : livros) {
            LivroResponseDTO responseDto = new LivroResponseDTO();
            responseDto.setId(livro.getId());
            responseDto.setTitulo(livro.getTitulo());
            responseDto.setAutor(livro.getAutor());
            responseDto.setIsbn(livro.getIsbn());
            responseDto.setAnoPublicacao(livro.getAnoPublicacao());
            responseDto.setGenero(livro.getGenero());
            responseDto.setQuantidadeTotal(livro.getQuantidadeTotal());
            responseDto.setQuantidadeDisponivel(livro.getQuantidadeDisponivel());

            resultado.add(responseDto);
        }
        return resultado;
    }

    public LivroResponseDTO buscarPorId(Long id) {
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro de ID " + id + " não encontrado"));
        LivroResponseDTO responseDto = new LivroResponseDTO();

        responseDto.setId(livro.getId());
        responseDto.setTitulo(livro.getTitulo());
        responseDto.setAutor(livro.getAutor());
        responseDto.setIsbn(livro.getIsbn());
        responseDto.setAnoPublicacao(livro.getAnoPublicacao());
        responseDto.setGenero(livro.getGenero());
        responseDto.setQuantidadeTotal(livro.getQuantidadeTotal());
        responseDto.setQuantidadeDisponivel(livro.getQuantidadeDisponivel());

        return responseDto;
    }

    public LivroResponseDTO atualizar(Long id, LivroRequestDTO livroAtualizado) {
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro de ID " + id + " não encontrado"));

        livro.setTitulo(livroAtualizado.getTitulo());
        livro.setAutor(livroAtualizado.getAutor());
        livro.setIsbn(livroAtualizado.getIsbn());
        livro.setAnoPublicacao(livroAtualizado.getAnoPublicacao());
        livro.setGenero(livroAtualizado.getGenero());
        livro.setQuantidadeTotal(livroAtualizado.getQuantidadeTotal());
        livro.setQuantidadeDisponivel(livroAtualizado.getQuantidadeDisponivel());

        Livro livroSalvo = livroRepository.save(livro);

        LivroResponseDTO responseDto = new LivroResponseDTO();
        responseDto.setId(livroSalvo.getId());
        responseDto.setTitulo(livroSalvo.getTitulo());
        responseDto.setAutor(livroSalvo.getAutor());
        responseDto.setIsbn(livroSalvo.getIsbn());
        responseDto.setAnoPublicacao(livroSalvo.getAnoPublicacao());
        responseDto.setGenero(livroSalvo.getGenero());
        responseDto.setQuantidadeTotal(livroSalvo.getQuantidadeTotal());
        responseDto.setQuantidadeDisponivel(livroSalvo.getQuantidadeDisponivel());

        return responseDto;
    }

    public void deletar(Long id) {
        livroRepository.deleteById(id);
    }
}
