package com.hubnet.auth;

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

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveFazerLoginComoAdminEConsultarPerfil() throws Exception {
        String token = autenticar("admin@hubnet.local", "Admin@123");

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@hubnet.local"))
                .andExpect(jsonPath("$.perfil").value("ADMIN"));
    }

    @Test
    void deveRecusarLoginComSenhaIncorreta() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "email", "admin@hubnet.local",
                "senha", "SenhaErrada"
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos."));
    }

    @Test
    void deveBloquearAtendenteAoTentarListarUsuarios() throws Exception {
        String tokenAtendente = autenticar("atendente@hubnet.local", "Atendente@123");

        mockMvc.perform(get("/api/usuarios")
                        .header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirAdminCriarNovoUsuario() throws Exception {
        String tokenAdmin = autenticar("admin@hubnet.local", "Admin@123");
        String body = objectMapper.writeValueAsString(Map.of(
                "nome", "Lucas Martins",
                "email", "lucas.martins@hubnet.local",
                "senha", "Senha@123",
                "perfil", "TECNICO"
        ));

        mockMvc.perform(post("/api/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("lucas.martins@hubnet.local"))
                .andExpect(jsonPath("$.perfil").value("TECNICO"));
    }

    @Test
    void deveValidarCamposObrigatoriosNoLogin() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "email", "invalido",
                "senha", ""
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.email").exists())
                .andExpect(jsonPath("$.erros.senha").exists());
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
