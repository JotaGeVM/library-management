package io.github.jotagevm.librarymanagement.controller;

import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import io.github.jotagevm.librarymanagement.model.Emprestimo;
import io.github.jotagevm.librarymanagement.service.EmprestimoService;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {
    private final EmprestimoService emprestimoService;

    public EmprestimoController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @GetMapping
    public List<Emprestimo> listarTodos() {
        return emprestimoService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Emprestimo> buscarPorId(@PathVariable Long id) {
        Optional<Emprestimo> emprestimo = emprestimoService.buscarPorId(id);
        if (emprestimo.isPresent()) {
            return ResponseEntity.ok(emprestimo.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/livro/{livroId}/usuario/{usuarioId}")
    public ResponseEntity<Emprestimo> realizarEmprestimo(@PathVariable Long livroId, @PathVariable Long usuarioId) {
        Emprestimo emprestimoSalvo = emprestimoService.realizarEmprestimo(livroId, usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(emprestimoSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Emprestimo> atualizar(@PathVariable Long id, @RequestBody Emprestimo emprestimoAtualizado) {
        Emprestimo emprestimo = emprestimoService.atualizar(id, emprestimoAtualizado);
        return ResponseEntity.ok(emprestimo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        emprestimoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/devolver")
    public ResponseEntity<Emprestimo> devolverEmprestimo(@PathVariable Long id) {
        Emprestimo emprestimo = emprestimoService.devolverEmprestimo(id);
        return ResponseEntity.ok(emprestimo);
    }
}
