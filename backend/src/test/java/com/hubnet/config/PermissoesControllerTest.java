package com.hubnet.config;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PermissoesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveGarantirPermissoesPorPerfilNoBackend() throws Exception {
        String tokenAdmin = autenticar("admin@hubnet.local", "Admin@123");
        String tokenAtendente = autenticar("atendente@hubnet.local", "Atendente@123");
        String tokenTecnico = autenticar("tecnico@hubnet.local", "Tecnico@123");

        // Rotas protegidas exigem login
        mockMvc.perform(get("/api/clientes")).andExpect(status().isUnauthorized());

        // Admin acessa usuários, clientes, chamados, agenda e painel
        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/painel").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk());

        // Atendente acessa clientes e chamados, mas não acessa usuários nem minhas visitas de técnico
        mockMvc.perform(get("/api/clientes").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/visitas/minhas").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isForbidden());

        // Técnico acessa apenas suas visitas
        mockMvc.perform(get("/api/visitas/minhas").header("Authorization", "Bearer " + tokenTecnico))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/chamados").header("Authorization", "Bearer " + tokenTecnico))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/visitas").header("Authorization", "Bearer " + tokenTecnico))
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
