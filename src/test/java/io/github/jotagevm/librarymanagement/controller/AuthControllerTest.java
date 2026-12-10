package io.github.jotagevm.librarymanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import io.github.jotagevm.librarymanagement.dto.LoginRequestDto;
import io.github.jotagevm.librarymanagement.dto.RegistroRequestDto;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private RegistroRequestDto registroValido(String email, String cpf) {
        RegistroRequestDto dto = new RegistroRequestDto();
        dto.setNome("Usuário Teste");
        dto.setEmail(email);
        dto.setCpf(cpf);
        dto.setTelefone("11999990000" + cpf.substring(cpf.length() - 1));
        dto.setSenha("senha123");
        return dto;
    }

    @Test
    void endpointProtegidoRejeitaRequisicaoSemToken() throws Exception {
        // Sem AuthenticationEntryPoint customizado, Spring Security devolve 403 (não 401)
        // para requisição sem autenticação — o importante aqui é que não é 200.
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarELogarRetornamTokenValidoQueDesbloqueiaEndpointProtegido() throws Exception {
        RegistroRequestDto registro = registroValido("usuario.auth@teste.com", "11122233344");

        mockMvc.perform(post("/auth/registrar")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registro)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("usuario.auth@teste.com"));

        LoginRequestDto login = new LoginRequestDto();
        login.setEmail("usuario.auth@teste.com");
        login.setSenha("senha123");

        String resposta = mockMvc.perform(post("/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(resposta).get("token").asText();

        mockMvc.perform(get("/usuarios").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void loginComSenhaErradaRetorna401() throws Exception {
        mockMvc.perform(post("/auth/registrar")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registroValido("usuario.senha.errada@teste.com", "22233344455"))))
                .andExpect(status().isCreated());

        LoginRequestDto login = new LoginRequestDto();
        login.setEmail("usuario.senha.errada@teste.com");
        login.setSenha("senha-errada");

        mockMvc.perform(post("/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());
    }
}
