package com.hubnet.chamado;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarComentarioRequest(
        @NotBlank(message = "Escreva um comentário antes de enviar.")
        @Size(max = 1500, message = "O comentário pode ter no máximo 1500 caracteres.")
        String mensagem
) {
}
