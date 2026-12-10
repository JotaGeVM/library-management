package io.github.jotagevm.librarymanagement.controller;

import io.github.jotagevm.librarymanagement.dto.ConexaoResponseDto;
import io.github.jotagevm.librarymanagement.service.ConexaoService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/conexoes")
public class ConexaoController {
    private final ConexaoService conexaoService;

    public ConexaoController(ConexaoService conexaoService) {
        this.conexaoService = conexaoService;
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<ConexaoResponseDto> listarConexoesDoUsuario(@PathVariable Long usuarioId) {
        return conexaoService.listarConexoesDoUsuario(usuarioId);
    }
}
