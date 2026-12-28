package com.hubnet.visita;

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
class VisitaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveImpedirDuasVisitasNoMesmoHorarioEPermitirTecnicoConcluir() throws Exception {
        String tokenAtendente = autenticar("atendente@hubnet.local", "Atendente@123");
        String tokenTecnico = autenticar("tecnico@hubnet.local", "Tecnico@123");

        MvcResult tecnicosResult = mockMvc.perform(get("/api/visitas/tecnicos")
                        .header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode listaTecnicos = objectMapper.readTree(tecnicosResult.getResponse().getContentAsString());
        long tecnicoId = -1;
        for (JsonNode item : listaTecnicos) {
            if ("tecnico@hubnet.local".equals(item.get("email").asText())) {
                tecnicoId = item.get("id").asLong();
                break;
            }
        }

        long chamado1 = criarChamado(tokenAtendente, "Queda intermitente", "Vila Nova");
        long chamado2 = criarChamado(tokenAtendente, "Troca de conector", "Centro");

        LocalDateTime inicio = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime fim = inicio.plusHours(1);

        MvcResult visitaResult = mockMvc.perform(post("/api/visitas")
                        .header("Authorization", "Bearer " + tokenAtendente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "chamadoId", chamado1,
                                "tecnicoId", tecnicoId,
                                "inicioPrevisto", inicio.toString(),
                                "fimPrevisto", fim.toString()
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("AGENDADA"))
                .andReturn();
        long visitaId = objectMapper.readTree(visitaResult.getResponse().getContentAsString()).get("id").asLong();

        // Conflito no mesmo horário (10:30 até 11:30 cruza com 10:00 até 11:00)
        mockMvc.perform(post("/api/visitas")
                        .header("Authorization", "Bearer " + tokenAtendente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "chamadoId", chamado2,
                                "tecnicoId", tecnicoId,
                                "inicioPrevisto", inicio.plusMinutes(30).toString(),
                                "fimPrevisto", fim.plusMinutes(30).toString()
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Este técnico já possui uma visita agendada nesse horário."));

        // Técnico visualiza, inicia e conclui sua visita
        mockMvc.perform(get("/api/visitas/minhas")
                        .header("Authorization", "Bearer " + tokenTecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(visitaId));

        mockMvc.perform(patch("/api/visitas/" + visitaId + "/iniciar")
                        .header("Authorization", "Bearer " + tokenTecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("EM_ATENDIMENTO"));

        mockMvc.perform(patch("/api/visitas/" + visitaId + "/concluir")
                        .header("Authorization", "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("solucao", "Conector óptico substituído e sinal normalizado."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("CONCLUIDA"))
                .andExpect(jsonPath("$.solucao").value("Conector óptico substituído e sinal normalizado."));
    }

    private long criarChamado(String token, String titulo, String bairro) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/chamados")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "titulo", titulo,
                                "descricao", "Descrição de teste para visita",
                                "bairro", bairro,
                                "prioridade", "MEDIA"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private String autenticar(String email, String senha) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "senha", senha))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }
}
