package io.github.jotagevm.librarymanagement.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    private final String secret;
    private final long expiracaoMs;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiracaoMs) {
        // Falha aqui, no boot (bean singleton, instanciado no startup do contexto) — nunca
        // com um valor placeholder rodando parcialmente.
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET ausente ou menor que 32 bytes. Defina a variável de ambiente JWT_SECRET "
                            + "com uma chave de pelo menos 32 bytes antes de iniciar a aplicação.");
        }
        this.secret = secret;
        this.expiracaoMs = expiracaoMs;
    }

    private SecretKey chave() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String gerarToken(String email) {
        return Jwts.builder().subject(email).issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiracaoMs)).signWith(chave()).compact();
    }

    public String extrairEmail(String token) {
        return Jwts.parser().verifyWith(chave()).build().parseSignedClaims(token).getPayload().getSubject();
    }

    public boolean tokenValido(String token) {
        try {
            Jwts.parser().verifyWith(chave()).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
