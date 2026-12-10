package io.github.jotagevm.librarymanagement.controller;

import io.github.jotagevm.librarymanagement.dto.SolicitacaoRecallRequestDto;
import io.github.jotagevm.librarymanagement.dto.SolicitacaoRecallResponseDto;
import io.github.jotagevm.librarymanagement.service.SolicitacaoRecallService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/solicitacoes-recall")
public class SolicitacaoRecallController {
    private final SolicitacaoRecallService solicitacaoRecallService;

    public SolicitacaoRecallController(SolicitacaoRecallService solicitacaoRecallService) {
        this.solicitacaoRecallService = solicitacaoRecallService;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoRecallResponseDto> criar(@RequestBody @Valid SolicitacaoRecallRequestDto dto,
            Authentication authentication) {
        SolicitacaoRecallResponseDto recall = solicitacaoRecallService.criar(dto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(recall);
    }

    @PutMapping("/{id}/atender")
    public ResponseEntity<SolicitacaoRecallResponseDto> atender(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(solicitacaoRecallService.atender(id, authentication.getName()));
    }

    @PutMapping("/{id}/recusar")
    public ResponseEntity<SolicitacaoRecallResponseDto> recusar(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(solicitacaoRecallService.recusar(id, authentication.getName()));
    }
}
