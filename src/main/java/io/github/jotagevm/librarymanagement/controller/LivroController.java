package io.github.jotagevm.librarymanagement.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import jakarta.validation.Valid;

import java.util.List;

import io.github.jotagevm.librarymanagement.dto.*;
import io.github.jotagevm.librarymanagement.service.LivroService;

@RestController
@RequestMapping("/livros")
public class LivroController {
    private final LivroService livroService;

    public LivroController(LivroService livroService) {
        this.livroService = livroService;
    }

    @GetMapping
    public List<LivroResponseDto> listarTodos() {
        return livroService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<LivroResponseDto> buscarPorId(@PathVariable Long id) {
        LivroResponseDto livro = livroService.buscarPorId(id);
        return ResponseEntity.ok(livro);
    }

    @PostMapping
    public ResponseEntity<LivroResponseDto> cadastrar(@RequestBody @Valid LivroRequestDto livroDto,
            Authentication authentication) {
        LivroResponseDto livroSalvo = livroService.cadastrar(livroDto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(livroSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LivroResponseDto> atualizar(@PathVariable Long id,
            @RequestBody @Valid LivroRequestDto livroAtualizado, Authentication authentication) {
        LivroResponseDto livro = livroService.atualizar(id, livroAtualizado, authentication.getName());
        return ResponseEntity.ok(livro);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id, Authentication authentication) {
        livroService.deletar(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/lote")
    public ResponseEntity<List<LivroResponseDto>> cadastrarLote(@RequestBody @Valid List<LivroRequestDto> livrosDto,
            Authentication authentication) {
        List<LivroResponseDto> livrosSalvos = livroService.cadastrarLote(livrosDto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(livrosSalvos);
    }
}
