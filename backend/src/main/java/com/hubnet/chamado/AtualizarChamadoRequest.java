package com.hubnet.chamado;

import java.time.LocalDateTime;

public record AtualizarChamadoRequest(
        SituacaoChamado situacao,
        PrioridadeChamado prioridade,
        LocalDateTime prazoEm
) {
}
