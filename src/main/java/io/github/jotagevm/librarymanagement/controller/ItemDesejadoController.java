package io.github.jotagevm.librarymanagement.controller;

import io.github.jotagevm.librarymanagement.dto.ItemDesejadoRequestDto;
import io.github.jotagevm.librarymanagement.dto.ItemDesejadoResponseDto;
import io.github.jotagevm.librarymanagement.service.ItemDesejadoService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/itens-desejados")
public class ItemDesejadoController {
    private final ItemDesejadoService itemDesejadoService;

    public ItemDesejadoController(ItemDesejadoService itemDesejadoService) {
        this.itemDesejadoService = itemDesejadoService;
    }

    @GetMapping("/meus")
    public List<ItemDesejadoResponseDto> listarMeusItens(Authentication authentication) {
        return itemDesejadoService.listarMeusItens(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<ItemDesejadoResponseDto> adicionar(@RequestBody @Valid ItemDesejadoRequestDto dto,
            Authentication authentication) {
        ItemDesejadoResponseDto item = itemDesejadoService.adicionar(dto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id, Authentication authentication) {
        itemDesejadoService.remover(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
