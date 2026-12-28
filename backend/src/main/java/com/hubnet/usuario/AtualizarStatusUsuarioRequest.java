package com.hubnet.usuario;

import jakarta.validation.constraints.NotNull;

public record AtualizarStatusUsuarioRequest(
        @NotNull(message = "Informe se o usuário deve ficar ativo ou inativo.")
        Boolean ativo
) {
}
