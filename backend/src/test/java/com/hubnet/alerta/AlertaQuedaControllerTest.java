package com.hubnet.alerta;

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

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AlertaQuedaControllerTest {

    private static final String MONITOR_KEY = "chave_monitor_teste_hubnet";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveRecusarIntegracaoSemChaveValida() throws Exception {
        mockMvc.perform(post("/api/integracao/monitor/quedas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "bairro", "Bela Vista",
                                "clientesAfetados", 3
                        ))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveCriarUmUnicoAlertaEUmUnicoChamadoSemDuplicar() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "bairro", "Parque das Flores",
                "clientesAfetados", 3,
                "clientesIds", List.of()
        ));

        MvcResult primeiro = mockMvc.perform(post("/api/integracao/monitor/quedas")
                        .header("X-Monitor-Key", MONITOR_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.alertaJaExistia").value(false))
                .andReturn();

        JsonNode json1 = objectMapper.readTree(primeiro.getResponse().getContentAsString());
        long alertaId1 = json1.get("id").asLong();
        long chamadoId1 = json1.get("chamadoId").asLong();

        // Segunda notificação para o mesmo bairro não deve criar alerta nem chamado duplicado
        MvcResult segundo = mockMvc.perform(post("/api/integracao/monitor/quedas")
                        .header("X-Monitor-Key", MONITOR_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "bairro", "Parque das Flores",
                                "clientesAfetados", 4,
                                "clientesIds", List.of()
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertaJaExistia").value(true))
                .andExpect(jsonPath("$.clientesAfetados").value(4))
                .andReturn();

        JsonNode json2 = objectMapper.readTree(segundo.getResponse().getContentAsString());
        assertThat(json2.get("id").asLong()).isEqualTo(alertaId1);
        assertThat(json2.get("chamadoId").asLong()).isEqualTo(chamadoId1);

        // Admin resolve o alerta
        String tokenAdmin = autenticarAdmin();
        mockMvc.perform(patch("/api/alertas/" + alertaId1 + "/resolver")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("RESOLVIDO"));
    }

    private String autenticarAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "admin@hubnet.local",
                                "senha", "Admin@123"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
