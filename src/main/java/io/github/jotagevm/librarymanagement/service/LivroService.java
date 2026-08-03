package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.model.Livro;
import io.github.jotagevm.librarymanagement.repository.LivroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LivroService {
    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    public Livro salvar(Livro livro) {
        return livroRepository.save(livro);
    }

    public List<Livro> listarTodos() {
        return livroRepository.findAll();
    }

    public Optional<Livro> buscarPorId(Long id) {
        return livroRepository.findById(id);
    }

    public Livro atualizar(Long id, Livro LivroAtualizado) {
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livro de ID " + id + " não encontrado"));
        livro.setTitulo(LivroAtualizado.getTitulo());
        livro.setAutor(LivroAtualizado.getAutor());
        livro.setIsbn(LivroAtualizado.getIsbn());
        livro.setAnoPublicacao(LivroAtualizado.getAnoPublicacao());
        livro.setGenero(LivroAtualizado.getGenero());
        livro.setQuantidadeTotal(LivroAtualizado.getQuantidadeTotal());
        livro.setQuantidadeDisponivel(LivroAtualizado.getQuantidadeDisponivel());
        return livroRepository.save(livro);
    }

    public void deletar(Long id) {
        livroRepository.deleteById(id);
    }
}
