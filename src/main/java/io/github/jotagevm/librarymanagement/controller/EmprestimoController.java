package io.github.jotagevm.librarymanagement.controller;

import org.springframework.security.core.Authentication;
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

    @GetMapping("/livro/{livroId}/corrente")
    public List<EmprestimoResponseDto> listarCorrenteDoLivro(@PathVariable Long livroId) {
        return emprestimoService.listarCorrenteDoLivro(livroId);
    }

    // Cria só o primeiro elo da corrente: o dono original empresta direto pra alguém.
    // Repasses adiante na corrente passam por /solicitacoes-repasse.
    @PostMapping
    public ResponseEntity<EmprestimoResponseDto> criarEmprestimoInicial(
            @RequestBody @Valid EmprestimoRequestDto dto, Authentication authentication) {
        EmprestimoResponseDto emprestimoSalvo = emprestimoService.criarEmprestimoInicial(dto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(emprestimoSalvo);
    }
}
