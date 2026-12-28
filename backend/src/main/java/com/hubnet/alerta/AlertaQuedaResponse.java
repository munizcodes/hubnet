package com.hubnet.alerta;

import java.time.LocalDateTime;

public record AlertaQuedaResponse(
        Long id,
        String bairro,
        int clientesAfetados,
        SituacaoAlerta situacao,
        Long chamadoId,
        String chamadoTitulo,
        LocalDateTime detectadoEm,
        LocalDateTime resolvidoEm,
        boolean alertaJaExistia
) {
    public static AlertaQuedaResponse from(AlertaQueda alerta, boolean alertaJaExistia) {
        return new AlertaQuedaResponse(
                alerta.getId(),
                alerta.getBairro(),
                alerta.getClientesAfetados(),
                alerta.getSituacao(),
                alerta.getChamado().getId(),
                alerta.getChamado().getTitulo(),
                alerta.getDetectadoEm(),
                alerta.getResolvidoEm(),
                alertaJaExistia
        );
    }
}
