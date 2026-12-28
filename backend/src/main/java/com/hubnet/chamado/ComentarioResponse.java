package com.hubnet.chamado;

import java.time.LocalDateTime;

public record ComentarioResponse(
        Long id,
        String usuarioNome,
        String mensagem,
        LocalDateTime criadoEm
) {
    public static ComentarioResponse from(ChamadoComentario item) {
        return new ComentarioResponse(
                item.getId(),
                item.getUsuario().getNome(),
                item.getMensagem(),
                item.getCriadoEm()
        );
    }
}
