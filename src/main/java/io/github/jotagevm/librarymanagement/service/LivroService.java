package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.LivroRequestDto;
import io.github.jotagevm.librarymanagement.dto.LivroResponseDto;
import io.github.jotagevm.librarymanagement.exception.LivroNaoEncontradoException;
import io.github.jotagevm.librarymanagement.model.Livro;
import io.github.jotagevm.librarymanagement.repository.LivroRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LivroService {
    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    private Livro converterEntidade(LivroRequestDto dto) {
        Livro livro = new Livro();
        preencherCampos(livro, dto);
        return livro;
    }

    private LivroResponseDto converterDto(Livro livro) {
        LivroResponseDto dto = new LivroResponseDto();
        dto.setId(livro.getId());
        dto.setTitulo(livro.getTitulo());
        dto.setAutor(livro.getAutor());
        dto.setIsbn(livro.getIsbn());
        dto.setAnoPublicacao(livro.getAnoPublicacao());
        dto.setGenero(livro.getGenero());
        dto.setQuantidadeTotal(livro.getQuantidadeTotal());
        dto.setQuantidadeDisponivel(livro.getQuantidadeDisponivel());
        return dto;
    }

    private void preencherCampos(Livro livro, LivroRequestDto dto) {
        livro.setTitulo(dto.getTitulo());
        livro.setAutor(dto.getAutor());
        livro.setIsbn(dto.getIsbn());
        livro.setAnoPublicacao(dto.getAnoPublicacao());
        livro.setGenero(dto.getGenero());
        livro.setQuantidadeTotal(dto.getQuantidadeTotal());
        livro.setQuantidadeDisponivel(dto.getQuantidadeDisponivel());
    }

    public LivroResponseDto salvar(LivroRequestDto dto) {
        Livro livro = livroRepository.save(converterEntidade(dto));
        return converterDto(livro);
    }

    public List<LivroResponseDto> listarTodos() {
        return livroRepository.findAll().stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    public LivroResponseDto buscarPorId(Long id) {
        return livroRepository.findById(id)
                .map(this::converterDto)
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro de ID " + id + " não encontrado"));
    }

    public LivroResponseDto atualizar(Long id, LivroRequestDto dto) {
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro de ID " + id + " não encontrado"));

        preencherCampos(livro, dto);

        Livro livroSalvo = livroRepository.save(livro);

        return converterDto(livroSalvo);
    }

    public void deletar(Long id) {
        livroRepository.deleteById(id);
    }

    public List<LivroResponseDto> salvarLote(List<LivroRequestDto> livrosDto) {
        List<Livro> livros = livrosDto.stream()
                .map(this::converterEntidade)
                .collect(Collectors.toList());

        List<Livro> livrosSalvos = livroRepository.saveAll(livros);

        return livrosSalvos.stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }
}
