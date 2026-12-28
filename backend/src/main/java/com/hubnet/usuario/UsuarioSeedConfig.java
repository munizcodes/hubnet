package com.hubnet.usuario;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class UsuarioSeedConfig {

    @Bean
    @Order(1)
    ApplicationRunner criarUsuariosIniciais(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            // Garante usuários fictícios iniciais apenas quando o banco ainda está vazio
            if (usuarioRepository.count() > 0) {
                return;
            }

            List<Usuario> iniciais = List.of(
                    new Usuario("Carlos Henrique", "admin@hubnet.local", passwordEncoder.encode("Admin@123"), PerfilUsuario.ADMIN),
                    new Usuario("Fernanda Lima", "atendente@hubnet.local", passwordEncoder.encode("Atendente@123"), PerfilUsuario.ATENDENTE),
                    new Usuario("Rafael Souza", "tecnico@hubnet.local", passwordEncoder.encode("Tecnico@123"), PerfilUsuario.TECNICO)
            );
            usuarioRepository.saveAll(iniciais);
        };
    }
}
