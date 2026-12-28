package com.hubnet.alerta;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record RegistrarQuedaRequest(
        @NotBlank(message = "Informe o bairro afetado.")
        String bairro,

        @Min(value = 3, message = "A queda geral exige ao menos 3 clientes afetados.")
        int clientesAfetados,

        List<Long> clientesIds
) {
}
