package io.github.jotagevm.librarymanagement.controller;

import io.github.jotagevm.librarymanagement.dto.SolicitacaoDevolucaoRequestDto;
import io.github.jotagevm.librarymanagement.dto.SolicitacaoDevolucaoResponseDto;
import io.github.jotagevm.librarymanagement.service.SolicitacaoDevolucaoService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/solicitacoes-devolucao")
public class SolicitacaoDevolucaoController {
    private final SolicitacaoDevolucaoService solicitacaoDevolucaoService;

    public SolicitacaoDevolucaoController(SolicitacaoDevolucaoService solicitacaoDevolucaoService) {
        this.solicitacaoDevolucaoService = solicitacaoDevolucaoService;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoDevolucaoResponseDto> criar(
            @RequestBody @Valid SolicitacaoDevolucaoRequestDto dto, Authentication authentication) {
        SolicitacaoDevolucaoResponseDto solicitacao = solicitacaoDevolucaoService.criar(dto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitacao);
    }

    @PutMapping("/{id}/atender")
    public ResponseEntity<SolicitacaoDevolucaoResponseDto> atender(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(solicitacaoDevolucaoService.atender(id, authentication.getName()));
    }

    @PutMapping("/{id}/recusar")
    public ResponseEntity<SolicitacaoDevolucaoResponseDto> recusar(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(solicitacaoDevolucaoService.recusar(id, authentication.getName()));
    }
}
