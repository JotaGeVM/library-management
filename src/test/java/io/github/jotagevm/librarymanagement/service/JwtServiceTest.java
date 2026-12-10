package io.github.jotagevm.librarymanagement.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    @Test
    void falhaAoCriarComSegredoAusente() {
        assertThatThrownBy(() -> new JwtService(null, 86_400_000L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");
    }

    @Test
    void falhaAoCriarComSegredoMenorQue32Bytes() {
        assertThatThrownBy(() -> new JwtService("2021", 86_400_000L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");
    }

    @Test
    void criaComSegredoDe32BytesOuMais() {
        JwtService jwtService = new JwtService("a".repeat(32), 86_400_000L);

        String token = jwtService.gerarToken("teste@teste.com");

        assertThat(jwtService.extrairEmail(token)).isEqualTo("teste@teste.com");
        assertThat(jwtService.tokenValido(token)).isTrue();
    }

    @Test
    void tokenInvalidoNaoPassaNaValidacao() {
        JwtService jwtService = new JwtService("a".repeat(32), 86_400_000L);

        assertThat(jwtService.tokenValido("token-adulterado")).isFalse();
    }
}
