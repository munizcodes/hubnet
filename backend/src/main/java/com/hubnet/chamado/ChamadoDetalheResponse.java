package com.hubnet.chamado;

import java.util.List;

public record ChamadoDetalheResponse(
        ChamadoResumoResponse chamado,
        List<HistoricoResponse> historico,
        List<ComentarioResponse> comentarios
) {
}
