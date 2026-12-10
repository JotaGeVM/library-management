package io.github.jotagevm.librarymanagement.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import io.github.jotagevm.librarymanagement.dto.UsuarioPublicoResponseDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioRequestDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Diretório público (ex: autocomplete ao criar um repasse) — nunca email/telefone/cpf de terceiros.
    @GetMapping
    public List<UsuarioPublicoResponseDto> listarTodos() {
        return usuarioService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioPublicoResponseDto> buscarPorId(@PathVariable Long id) {
        UsuarioPublicoResponseDto usuario = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(usuario);
    }

    // Dados completos (email, cpf, telefone) só sobre o próprio usuário autenticado.
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDto> buscarMeuPerfil(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.buscarMeuPerfil(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDto> criar(@RequestBody @Valid UsuarioRequestDto usuarioDto) {
        UsuarioResponseDto usuarioSalvo = usuarioService.salvar(usuarioDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioSalvo);
    }

    // Sem conceito de admin nesse domínio: só o próprio dono do cadastro pode editar/apagar.
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> atualizar(@PathVariable Long id,
            @RequestBody @Valid UsuarioRequestDto usuarioDto, Authentication authentication) {
        UsuarioResponseDto usuario = usuarioService.atualizar(id, usuarioDto, authentication.getName());
        return ResponseEntity.ok(usuario);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id, Authentication authentication) {
        usuarioService.deletar(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
