package com.hubnet.chamado;

import java.time.LocalDateTime;
import java.util.List;

public record HistoricoResponse(
        Long id,
        String usuarioNome,
        String descricao,
        LocalDateTime criadoEm
) {
    public static HistoricoResponse from(ChamadoHistorico item) {
        return new HistoricoResponse(
                item.getId(),
                item.getUsuario() != null ? item.getUsuario().getNome() : "Sistema",
                item.getDescricao(),
                item.getCriadoEm()
        );
    }
}
