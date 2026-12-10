package io.github.jotagevm.librarymanagement.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import io.github.jotagevm.librarymanagement.dto.AuthResponseDto;
import io.github.jotagevm.librarymanagement.dto.LoginRequestDto;
import io.github.jotagevm.librarymanagement.dto.RegistroRequestDto;
import io.github.jotagevm.librarymanagement.exception.CredenciaisInvalidasException;
import io.github.jotagevm.librarymanagement.model.Usuario;
import io.github.jotagevm.librarymanagement.repository.UsuarioRepository;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponseDto registrar(RegistroRequestDto dto) {
        // Unicidade de email/cpf/telefone fica a cargo da constraint do banco
        // (DataIntegrityViolationException já tratada no GlobalExceptionHandler),
        // mesmo padrão já usado em UsuarioService.
        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setCpf(dto.getCpf());
        usuario.setTelefone(dto.getTelefone());
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuarioRepository.save(usuario);

        String token = jwtService.gerarToken(usuario.getEmail());
        return new AuthResponseDto(token, usuario.getEmail());
    }

    public AuthResponseDto login(LoginRequestDto dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new CredenciaisInvalidasException("Email ou senha inválidos"));

        if (usuario.getSenha() == null || !passwordEncoder.matches(dto.getSenha(), usuario.getSenha())) {
            throw new CredenciaisInvalidasException("Email ou senha inválidos");
        }

        String token = jwtService.gerarToken(usuario.getEmail());
        return new AuthResponseDto(token, usuario.getEmail());
    }
}
