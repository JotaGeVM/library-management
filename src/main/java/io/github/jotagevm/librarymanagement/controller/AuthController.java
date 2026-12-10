package io.github.jotagevm.librarymanagement.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import io.github.jotagevm.librarymanagement.dto.AuthResponseDto;
import io.github.jotagevm.librarymanagement.dto.LoginRequestDto;
import io.github.jotagevm.librarymanagement.dto.RegistroRequestDto;
import io.github.jotagevm.librarymanagement.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<AuthResponseDto> registrar(@Valid @RequestBody RegistroRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        return ResponseEntity.ok(authService.login(dto));
    }
}
