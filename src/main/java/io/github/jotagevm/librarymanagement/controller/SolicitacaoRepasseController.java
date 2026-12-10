package io.github.jotagevm.librarymanagement.controller;

import io.github.jotagevm.librarymanagement.dto.SolicitacaoRepasseRequestDto;
import io.github.jotagevm.librarymanagement.dto.SolicitacaoRepasseResponseDto;
import io.github.jotagevm.librarymanagement.service.SolicitacaoRepasseService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/solicitacoes-repasse")
public class SolicitacaoRepasseController {
    private final SolicitacaoRepasseService solicitacaoRepasseService;

    public SolicitacaoRepasseController(SolicitacaoRepasseService solicitacaoRepasseService) {
        this.solicitacaoRepasseService = solicitacaoRepasseService;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoRepasseResponseDto> criar(@RequestBody @Valid SolicitacaoRepasseRequestDto dto,
            Authentication authentication) {
        SolicitacaoRepasseResponseDto solicitacao = solicitacaoRepasseService.criar(dto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitacao);
    }

    @PutMapping("/{id}/aprovar")
    public ResponseEntity<SolicitacaoRepasseResponseDto> aprovar(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(solicitacaoRepasseService.aprovar(id, authentication.getName()));
    }

    @PutMapping("/{id}/rejeitar")
    public ResponseEntity<SolicitacaoRepasseResponseDto> rejeitar(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(solicitacaoRepasseService.rejeitar(id, authentication.getName()));
    }
}
