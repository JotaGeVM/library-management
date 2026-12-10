package io.github.jotagevm.librarymanagement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de ponta a ponta (MockMvc + H2, mesmo padrão do AuthControllerTest) focados nas regras
 * de negócio da V2 (rede P2P de empréstimo), não em cobertura ampla de CRUD.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RedeP2pFluxoTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();
    // static: cada @Test instancia a classe de novo (lifecycle PER_METHOD), mas o H2 da classe
    // inteira é compartilhado — precisa ser único no processo, não por instância de teste.
    private static final AtomicInteger sequencia = new AtomicInteger();

    private record Usuario(String email, String token, long id) {
    }

    private Usuario registrarUsuario(String nome) throws Exception {
        int n = sequencia.incrementAndGet();
        String email = "p2p." + n + "@teste.com";
        String cpf = String.format("%011d", 90000000000L + n);
        String telefone = "119" + String.format("%08d", n);

        String payload = """
                {"nome":"%s","email":"%s","cpf":"%s","telefone":"%s","senha":"senha123"}
                """.formatted(nome, email, cpf, telefone);

        String resposta = mockMvc.perform(post("/auth/registrar")
                        .contentType("application/json")
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(resposta).get("token").asText();

        String meuPerfil = mockMvc.perform(get("/usuarios/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(meuPerfil).get("id").asLong();

        return new Usuario(email, token, id);
    }

    private long criarLivro(Usuario dono, String isbn) throws Exception {
        String payload = """
                {"titulo":"Livro Teste","autor":"Autor","isbn":"%s","anoPublicacao":2020,"genero":"Ficção"}
                """.formatted(isbn);
        String resposta = mockMvc.perform(post("/livros")
                        .header("Authorization", "Bearer " + dono.token())
                        .contentType("application/json")
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(resposta).get("id").asLong();
    }

    private ResultActions criarEmprestimoInicial(Usuario dono, long livroId, Usuario novoDetentor) throws Exception {
        String payload = """
                {"livroId":%d,"novoDetentorId":%d}
                """.formatted(livroId, novoDetentor.id());
        return mockMvc.perform(post("/emprestimos")
                .header("Authorization", "Bearer " + dono.token())
                .contentType("application/json")
                .content(payload));
    }

    private long idDoJson(ResultActions resultado) throws Exception {
        return objectMapper.readTree(resultado.andReturn().getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void repasseSoAprovadoPeloElosAnteriorCorreto() throws Exception {
        Usuario dono = registrarUsuario("Dono");
        Usuario leitorB = registrarUsuario("LeitorB");
        Usuario leitorC = registrarUsuario("LeitorC");

        long livroId = criarLivro(dono, "1111111111111");
        long emprestimoId = idDoJson(criarEmprestimoInicial(dono, livroId, leitorB).andExpect(status().isCreated()));

        String payloadRepasse = """
                {"emprestimoAtivoId":%d,"novoDetentorId":%d}
                """.formatted(emprestimoId, leitorC.id());
        String respostaRepasse = mockMvc.perform(post("/solicitacoes-repasse")
                        .header("Authorization", "Bearer " + leitorB.token())
                        .contentType("application/json")
                        .content(payloadRepasse))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long solicitacaoId = objectMapper.readTree(respostaRepasse).get("id").asLong();

        // leitorC (não é o detentorAnterior do elo, que é o dono) não pode aprovar.
        mockMvc.perform(put("/solicitacoes-repasse/" + solicitacaoId + "/aprovar")
                        .header("Authorization", "Bearer " + leitorC.token()))
                .andExpect(status().isForbidden());

        // dono é o detentorAnterior do elo ativo (primeiro elo) e pode aprovar.
        mockMvc.perform(put("/solicitacoes-repasse/" + solicitacaoId + "/aprovar")
                        .header("Authorization", "Bearer " + dono.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADA"));

        mockMvc.perform(get("/livros/" + livroId).header("Authorization", "Bearer " + dono.token()))
                .andExpect(jsonPath("$.contadorCirculacao").value(2))
                .andExpect(jsonPath("$.status").value("EMPRESTADO"));
    }

    @Test
    void recallCancelaRepassePendenteAutomaticamente() throws Exception {
        Usuario dono = registrarUsuario("Dono2");
        Usuario leitorB = registrarUsuario("LeitorB2");
        Usuario leitorC = registrarUsuario("LeitorC2");

        long livroId = criarLivro(dono, "2222222222222");
        long emprestimoId = idDoJson(criarEmprestimoInicial(dono, livroId, leitorB).andExpect(status().isCreated()));

        String payloadRepasse = """
                {"emprestimoAtivoId":%d,"novoDetentorId":%d}
                """.formatted(emprestimoId, leitorC.id());
        String respostaRepasse = mockMvc.perform(post("/solicitacoes-repasse")
                        .header("Authorization", "Bearer " + leitorB.token())
                        .contentType("application/json")
                        .content(payloadRepasse))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long solicitacaoRepasseId = objectMapper.readTree(respostaRepasse).get("id").asLong();

        String payloadRecall = """
                {"livroId":%d,"prazoResposta":"%s"}
                """.formatted(livroId, LocalDateTime.now().plusDays(5));
        mockMvc.perform(post("/solicitacoes-recall")
                        .header("Authorization", "Bearer " + dono.token())
                        .contentType("application/json")
                        .content(payloadRecall))
                .andExpect(status().isCreated());

        // Repasse que estava PENDENTE foi cancelado (CANCELADA) automaticamente pelo recall.
        mockMvc.perform(put("/solicitacoes-repasse/" + solicitacaoRepasseId + "/aprovar")
                        .header("Authorization", "Bearer " + dono.token()))
                .andExpect(status().isConflict());
    }

    @Test
    void recallAtendidoFechaCorrenteInteiraEZeraContador() throws Exception {
        Usuario dono = registrarUsuario("Dono3");
        Usuario leitorB = registrarUsuario("LeitorB3");

        long livroId = criarLivro(dono, "3333333333333");
        criarEmprestimoInicial(dono, livroId, leitorB).andExpect(status().isCreated());

        String payloadRecall = """
                {"livroId":%d,"prazoResposta":"%s"}
                """.formatted(livroId, LocalDateTime.now().plusDays(5));
        String respostaRecall = mockMvc.perform(post("/solicitacoes-recall")
                        .header("Authorization", "Bearer " + dono.token())
                        .contentType("application/json")
                        .content(payloadRecall))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long recallId = objectMapper.readTree(respostaRecall).get("id").asLong();

        mockMvc.perform(put("/solicitacoes-recall/" + recallId + "/atender")
                        .header("Authorization", "Bearer " + dono.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATENDIDA"));

        mockMvc.perform(get("/livros/" + livroId).header("Authorization", "Bearer " + dono.token()))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"))
                .andExpect(jsonPath("$.contadorCirculacao").value(0));

        mockMvc.perform(get("/emprestimos/livro/" + livroId + "/corrente")
                        .header("Authorization", "Bearer " + dono.token()))
                .andExpect(jsonPath("$[0].status").value("FINALIZADO_DEVOLVIDO"));
    }

    @Test
    void bloqueioPorRecallVencidoImpedeNovoEmprestimo() throws Exception {
        Usuario dono = registrarUsuario("Dono4");
        Usuario leitorB = registrarUsuario("LeitorB4");
        Usuario leitorC = registrarUsuario("LeitorC4");

        long livroDoDono = criarLivro(dono, "4444444444444");
        criarEmprestimoInicial(dono, livroDoDono, leitorB).andExpect(status().isCreated());

        // Recall contra leitorB já com prazo vencido.
        String payloadRecall = """
                {"livroId":%d,"prazoResposta":"%s"}
                """.formatted(livroDoDono, LocalDateTime.now().minusDays(1));
        mockMvc.perform(post("/solicitacoes-recall")
                        .header("Authorization", "Bearer " + dono.token())
                        .contentType("application/json")
                        .content(payloadRecall))
                .andExpect(status().isCreated());

        // leitorC tenta emprestar um livro seu pra leitorB, que tem recall vencido pendente contra ele.
        long livroDoLeitorC = criarLivro(leitorC, "5555555555555");
        criarEmprestimoInicial(leitorC, livroDoLeitorC, leitorB)
                .andExpect(status().isConflict());
    }

    @Test
    void cicloAcidentalNaoGeraErro() throws Exception {
        Usuario a = registrarUsuario("A5");
        Usuario b = registrarUsuario("B5");

        long livroId = criarLivro(a, "6666666666666");
        long emprestimo1 = idDoJson(criarEmprestimoInicial(a, livroId, b).andExpect(status().isCreated()));

        // b repassa de volta pra a, que já esteve na corrente antes — deve ser permitido.
        String payloadRepasse = """
                {"emprestimoAtivoId":%d,"novoDetentorId":%d}
                """.formatted(emprestimo1, a.id());
        String respostaRepasse = mockMvc.perform(post("/solicitacoes-repasse")
                        .header("Authorization", "Bearer " + b.token())
                        .contentType("application/json")
                        .content(payloadRepasse))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long solicitacaoId = objectMapper.readTree(respostaRepasse).get("id").asLong();

        mockMvc.perform(put("/solicitacoes-repasse/" + solicitacaoId + "/aprovar")
                        .header("Authorization", "Bearer " + a.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADA"));

        mockMvc.perform(get("/livros/" + livroId).header("Authorization", "Bearer " + a.token()))
                .andExpect(jsonPath("$.contadorCirculacao").value(2));
    }

    @Test
    void devolucaoVoluntariaSoValeComAceiteDoDono() throws Exception {
        Usuario dono = registrarUsuario("Dono6");
        Usuario leitorB = registrarUsuario("LeitorB6");
        Usuario estranho = registrarUsuario("Estranho6");

        long livroId = criarLivro(dono, "7777777777777");
        criarEmprestimoInicial(dono, livroId, leitorB).andExpect(status().isCreated());

        String payload = """
                {"livroId":%d}
                """.formatted(livroId);
        String resposta = mockMvc.perform(post("/solicitacoes-devolucao")
                        .header("Authorization", "Bearer " + leitorB.token())
                        .contentType("application/json")
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andReturn().getResponse().getContentAsString();
        long solicitacaoId = objectMapper.readTree(resposta).get("id").asLong();

        // Quem não é o dono original não pode aceitar nem recusar.
        mockMvc.perform(put("/solicitacoes-devolucao/" + solicitacaoId + "/atender")
                        .header("Authorization", "Bearer " + estranho.token()))
                .andExpect(status().isForbidden());

        // Sem token nenhum: 401.
        mockMvc.perform(put("/solicitacoes-devolucao/" + solicitacaoId + "/atender"))
                .andExpect(status().isUnauthorized());

        // Dono aceita: fecha a corrente inteira, igual ao recall atendido.
        mockMvc.perform(put("/solicitacoes-devolucao/" + solicitacaoId + "/atender")
                        .header("Authorization", "Bearer " + dono.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATENDIDA"));

        mockMvc.perform(get("/livros/" + livroId).header("Authorization", "Bearer " + dono.token()))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"))
                .andExpect(jsonPath("$.contadorCirculacao").value(0));
    }

    @Test
    void donoPodeRecusarDevolucaoVoluntariaENadaMuda() throws Exception {
        Usuario dono = registrarUsuario("Dono7");
        Usuario leitorB = registrarUsuario("LeitorB7");

        long livroId = criarLivro(dono, "8888888888888");
        criarEmprestimoInicial(dono, livroId, leitorB).andExpect(status().isCreated());

        String payload = """
                {"livroId":%d}
                """.formatted(livroId);
        String resposta = mockMvc.perform(post("/solicitacoes-devolucao")
                        .header("Authorization", "Bearer " + leitorB.token())
                        .contentType("application/json")
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long solicitacaoId = objectMapper.readTree(resposta).get("id").asLong();

        mockMvc.perform(put("/solicitacoes-devolucao/" + solicitacaoId + "/recusar")
                        .header("Authorization", "Bearer " + dono.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECUSADA"));

        // Nada muda: livro continua emprestado com o mesmo detentor.
        mockMvc.perform(get("/livros/" + livroId).header("Authorization", "Bearer " + dono.token()))
                .andExpect(jsonPath("$.status").value("EMPRESTADO"))
                .andExpect(jsonPath("$.contadorCirculacao").value(1));
    }

    @Test
    void devolucaoVoluntariaComRecallJaPendenteEAtendidaNaHora() throws Exception {
        Usuario dono = registrarUsuario("Dono8");
        Usuario leitorB = registrarUsuario("LeitorB8");

        long livroId = criarLivro(dono, "9999999999999");
        criarEmprestimoInicial(dono, livroId, leitorB).andExpect(status().isCreated());

        String payloadRecall = """
                {"livroId":%d,"prazoResposta":"%s"}
                """.formatted(livroId, LocalDateTime.now().plusDays(5));
        mockMvc.perform(post("/solicitacoes-recall")
                        .header("Authorization", "Bearer " + dono.token())
                        .contentType("application/json")
                        .content(payloadRecall))
                .andExpect(status().isCreated());

        // Dono já estava pedindo de volta (recall pendente): a devolução voluntária é atendida na hora.
        String payloadDevolucao = """
                {"livroId":%d}
                """.formatted(livroId);
        mockMvc.perform(post("/solicitacoes-devolucao")
                        .header("Authorization", "Bearer " + leitorB.token())
                        .contentType("application/json")
                        .content(payloadDevolucao))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ATENDIDA"));

        mockMvc.perform(get("/livros/" + livroId).header("Authorization", "Bearer " + dono.token()))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"))
                .andExpect(jsonPath("$.contadorCirculacao").value(0));
    }

    @Test
    void listaDeUsuariosNaoExpoeDadosSensiveisDeTerceiros() throws Exception {
        Usuario a = registrarUsuario("Exposicao1");
        Usuario b = registrarUsuario("Exposicao2");

        mockMvc.perform(get("/usuarios").header("Authorization", "Bearer " + a.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").doesNotExist())
                .andExpect(jsonPath("$[0].cpf").doesNotExist())
                .andExpect(jsonPath("$[0].telefone").doesNotExist())
                .andExpect(jsonPath("$[0].nome").exists());

        mockMvc.perform(get("/usuarios/" + b.id()).header("Authorization", "Bearer " + a.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.nome").exists());

        mockMvc.perform(get("/usuarios/me").header("Authorization", "Bearer " + a.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(a.email()))
                .andExpect(jsonPath("$.cpf").exists());
    }

    @Test
    void soOProprioUsuarioPodeEditarOuApagarOProprioCadastro() throws Exception {
        Usuario a = registrarUsuario("DonoCadastroA");
        Usuario b = registrarUsuario("DonoCadastroB");

        String meuPerfilA = mockMvc.perform(get("/usuarios/me").header("Authorization", "Bearer " + a.token()))
                .andReturn().getResponse().getContentAsString();
        String cpfA = objectMapper.readTree(meuPerfilA).get("cpf").asText();
        String telefoneA = objectMapper.readTree(meuPerfilA).get("telefone").asText();

        String payloadEdicaoA = """
                {"nome":"DonoCadastroA Editado","email":"%s","cpf":"%s","telefone":"%s"}
                """.formatted(a.email(), cpfA, telefoneA);

        // b tenta editar o cadastro de a → 403.
        mockMvc.perform(put("/usuarios/" + a.id())
                        .header("Authorization", "Bearer " + b.token())
                        .contentType("application/json")
                        .content(payloadEdicaoA))
                .andExpect(status().isForbidden());

        // b tenta apagar o cadastro de a → 403.
        mockMvc.perform(delete("/usuarios/" + a.id())
                        .header("Authorization", "Bearer " + b.token()))
                .andExpect(status().isForbidden());

        // a edita o próprio cadastro → funciona.
        mockMvc.perform(put("/usuarios/" + a.id())
                        .header("Authorization", "Bearer " + a.token())
                        .contentType("application/json")
                        .content(payloadEdicaoA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("DonoCadastroA Editado"));

        // a apaga o próprio cadastro → funciona.
        mockMvc.perform(delete("/usuarios/" + a.id())
                        .header("Authorization", "Bearer " + a.token()))
                .andExpect(status().isNoContent());
    }
}
