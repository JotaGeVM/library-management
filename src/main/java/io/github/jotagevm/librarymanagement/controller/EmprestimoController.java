package io.github.jotagevm.librarymanagement.controller;

import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import io.github.jotagevm.librarymanagement.dto.EmprestimoRequestDto;
import io.github.jotagevm.librarymanagement.dto.EmprestimoResponseDto;
import io.github.jotagevm.librarymanagement.service.EmprestimoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {
    private final EmprestimoService emprestimoService;

    public EmprestimoController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @GetMapping
    public List<EmprestimoResponseDto> listarTodos() {
        return emprestimoService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmprestimoResponseDto> buscarPorId(@PathVariable Long id) {
        EmprestimoResponseDto emprestimo = emprestimoService.buscarPorId(id);
        return ResponseEntity.ok(emprestimo);
    }

    @PostMapping("/livro/{livroId}/usuario/{usuarioId}")
    public ResponseEntity<EmprestimoResponseDto> realizarEmprestimo(@PathVariable Long livroId,
            @PathVariable Long usuarioId) {
        EmprestimoResponseDto emprestimoSalvo = emprestimoService.realizarEmprestimo(livroId, usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(emprestimoSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmprestimoResponseDto> atualizar(@PathVariable Long id,
            @RequestBody @Valid EmprestimoRequestDto emprestimoAtualizado) {
        EmprestimoResponseDto emprestimo = emprestimoService.atualizar(id, emprestimoAtualizado);
        return ResponseEntity.ok(emprestimo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        emprestimoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/devolver")
    public ResponseEntity<EmprestimoResponseDto> devolverEmprestimo(@PathVariable Long id) {
        EmprestimoResponseDto emprestimo = emprestimoService.devolverEmprestimo(id);
        return ResponseEntity.ok(emprestimo);
    }
}
