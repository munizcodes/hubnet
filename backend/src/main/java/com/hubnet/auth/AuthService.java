package com.hubnet.auth;

import com.hubnet.common.RecursoNaoEncontradoException;
import com.hubnet.usuario.Usuario;
import com.hubnet.usuario.UsuarioRepository;
import com.hubnet.usuario.UsuarioResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UsuarioRepository usuarioRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    public LoginResponse autenticar(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.senha())
        );

        UsuarioAutenticado autenticado = (UsuarioAutenticado) authentication.getPrincipal();
        String token = jwtService.gerarToken(autenticado);
        Usuario usuario = usuarioRepository.findById(autenticado.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        return new LoginResponse(token, UsuarioResponse.from(usuario));
    }

    public UsuarioResponse buscarUsuarioAtual(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
        return UsuarioResponse.from(usuario);
    }
}
