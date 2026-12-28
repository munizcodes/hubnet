package com.hubnet.common;

import java.time.LocalDateTime;
import java.util.Map;

public record ErroApiResponse(
        String mensagem,
        Map<String, String> erros,
        LocalDateTime timestamp
) {
    public static ErroApiResponse simples(String mensagem) {
        return new ErroApiResponse(mensagem, Map.of(), LocalDateTime.now());
    }

    public static ErroApiResponse validacao(String mensagem, Map<String, String> erros) {
        return new ErroApiResponse(mensagem, erros, LocalDateTime.now());
    }
}
