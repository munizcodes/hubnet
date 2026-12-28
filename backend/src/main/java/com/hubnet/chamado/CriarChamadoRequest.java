package com.hubnet.chamado;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CriarChamadoRequest(
        @NotBlank(message = "Informe o título do chamado.")
        @Size(max = 160, message = "O título pode ter no máximo 160 caracteres.")
        String titulo,

        @NotBlank(message = "Descreva o problema relatado.")
        @Size(max = 2000, message = "A descrição pode ter no máximo 2000 caracteres.")
        String descricao,

        Long clienteId,

        String bairro,

        @NotNull(message = "Selecione a prioridade do chamado.")
        PrioridadeChamado prioridade,

        LocalDateTime prazoEm
) {
}
