package com.hubnet.auth;

import com.hubnet.usuario.PerfilUsuario;
import com.hubnet.usuario.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "chave_de_teste_para_jwt_com_mais_de_32_caracteres_hubnet";

    @Test
    void deveGerarEValidarTokenComEmailDoUsuario() {
        JwtService jwtService = new JwtService(SECRET, 60_000);
        Usuario usuario = new Usuario("Carlos Henrique", "admin@hubnet.local", "hash", PerfilUsuario.ADMIN);
        UsuarioAutenticado autenticado = new UsuarioAutenticado(usuario);

        String token = jwtService.gerarToken(autenticado);

        assertThat(jwtService.tokenValido(token)).isTrue();
        assertThat(jwtService.extrairEmail(token)).isEqualTo("admin@hubnet.local");
    }

    @Test
    void deveRejeitarTokenInvalidoOuExpirado() {
        JwtService jwtExpirado = new JwtService(SECRET, -1_000);
        Usuario usuario = new Usuario("Fernanda Lima", "atendente@hubnet.local", "hash", PerfilUsuario.ATENDENTE);

        String tokenExpirado = jwtExpirado.gerarToken(new UsuarioAutenticado(usuario));

        assertThat(jwtExpirado.tokenValido(tokenExpirado)).isFalse();
        assertThat(jwtExpirado.tokenValido("token.malformado.invalido")).isFalse();
    }

    @Test
    void deveExigirChaveComPeloMenos32Bytes() {
        assertThatThrownBy(() -> new JwtService("curta", 60_000))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
