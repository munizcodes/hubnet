package com.hubnet.painel;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PainelRelatorioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveRetornarIndicadoresDoPainelEExportarCsv() throws Exception {
        String tokenAdmin = autenticar("admin@hubnet.local", "Admin@123");

        mockMvc.perform(get("/api/painel")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chamadosPorSituacao.length()").value(4));

        MvcResult csvResult = mockMvc.perform(get("/api/relatorios/chamados.csv")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"relatorio-chamados-hubnet.csv\""))
                .andReturn();

        String csv = csvResult.getResponse().getContentAsString();
        assertThat(csv).contains("ID,Titulo,Tipo,Cliente,Bairro,Prioridade,Situacao,Atrasado,Prazo,CriadoEm,ResolvidoEm");
    }

    @Test
    void deveBloquearTecnicoNoPainelENoRelatorio() throws Exception {
        String tokenTecnico = autenticar("tecnico@hubnet.local", "Tecnico@123");

        mockMvc.perform(get("/api/painel")
                        .header("Authorization", "Bearer " + tokenTecnico))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/relatorios/chamados.csv")
                        .header("Authorization", "Bearer " + tokenTecnico))
                .andExpect(status().isForbidden());
    }

    private String autenticar(String email, String senha) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "senha", senha))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
