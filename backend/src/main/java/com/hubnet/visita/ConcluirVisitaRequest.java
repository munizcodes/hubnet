package com.hubnet.visita;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConcluirVisitaRequest(
        @NotBlank(message = "Descreva o que foi feito para concluir a visita.")
        @Size(max = 2000, message = "A solução pode ter no máximo 2000 caracteres.")
        String solucao
) {
}
