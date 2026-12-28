package com.hubnet.visita;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AgendarVisitaRequest(
        @NotNull(message = "Selecione o chamado.")
        Long chamadoId,

        @NotNull(message = "Selecione o técnico responsável.")
        Long tecnicoId,

        @NotNull(message = "Informe a data e hora de início da visita.")
        LocalDateTime inicioPrevisto,

        LocalDateTime fimPrevisto
) {
}
