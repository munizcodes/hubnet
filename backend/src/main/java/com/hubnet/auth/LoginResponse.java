package com.hubnet.auth;

import com.hubnet.usuario.UsuarioResponse;

public record LoginResponse(
        String token,
        UsuarioResponse usuario
) {
}
