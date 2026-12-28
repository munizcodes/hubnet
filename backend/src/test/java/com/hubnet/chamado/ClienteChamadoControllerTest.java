package com.hubnet.chamado;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClienteChamadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCadastrarClienteAbrirChamadoAtrasadoERegistrarHistoricoEComentario() throws Exception {
        String tokenAtendente = autenticar("atendente@hubnet.local", "Atendente@123");

        String clienteBody = objectMapper.writeValueAsString(Map.of(
                "nome", "Marina Fictícia Oliveira",
                "documento", "CLI-9001",
                "telefone", "(11) 90000-1001",
                "endereco", "Rua das Acácias, 120",
                "bairro", "Jardim Aurora",
                "planoId", 1,
                "situacaoConexao", "ATIVA"
        ));

        MvcResult clienteResult = mockMvc.perform(post("/api/clientes")
                        .header("Authorization", "Bearer " + tokenAtendente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bairro").value("Jardim Aurora"))
                .andReturn();

        long clienteId = objectMapper.readTree(clienteResult.getResponse().getContentAsString()).get("id").asLong();

        String chamadoBody = objectMapper.writeValueAsString(Map.of(
                "titulo", "Sem sinal óptico no roteador",
                "descricao", "Luz LOS piscando em vermelho desde a manhã.",
                "clienteId", clienteId,
                "prioridade", "ALTA",
                "prazoEm", LocalDateTime.now().minusHours(2).toString()
        ));

        MvcResult chamadoResult = mockMvc.perform(post("/api/chamados")
                        .header("Authorization", "Bearer " + tokenAtendente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(chamadoBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.atrasado").value(true))
                .andExpect(jsonPath("$.bairro").value("Jardim Aurora"))
                .andReturn();

        long chamadoId = objectMapper.readTree(chamadoResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/chamados/" + chamadoId)
                        .header("Authorization", "Bearer " + tokenAtendente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("situacao", "EM_ANDAMENTO"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("EM_ANDAMENTO"));

        mockMvc.perform(post("/api/chamados/" + chamadoId + "/comentarios")
                        .header("Authorization", "Bearer " + tokenAtendente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("mensagem", "Cliente confirmou presença após 14h."))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensagem").value("Cliente confirmou presença após 14h."));

        mockMvc.perform(get("/api/chamados/" + chamadoId)
                        .header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.historico.length()").value(3))
                .andExpect(jsonPath("$.comentarios.length()").value(1));
    }

    @Test
    void deveBloquearTecnicoNoCadastroDeClientes() throws Exception {
        String tokenTecnico = autenticar("tecnico@hubnet.local", "Tecnico@123");

        mockMvc.perform(get("/api/clientes")
                        .header("Authorization", "Bearer " + tokenTecnico))
                .andExpect(status().isForbidden());
    }

    private String autenticar(String email, String senha) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("email", email, "senha", senha));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }
}
