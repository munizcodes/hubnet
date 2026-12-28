package com.hubnet.chamado;

import java.time.LocalDateTime;

public record ChamadoResumoResponse(
        Long id,
        String titulo,
        String descricao,
        TipoChamado tipo,
        Long clienteId,
        String clienteNome,
        String bairro,
        PrioridadeChamado prioridade,
        SituacaoChamado situacao,
        LocalDateTime prazoEm,
        boolean atrasado,
        String criadoPorNome,
        LocalDateTime criadoEm,
        LocalDateTime resolvidoEm
) {
    public static ChamadoResumoResponse from(Chamado chamado) {
        return new ChamadoResumoResponse(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getDescricao(),
                chamado.getTipo(),
                chamado.getCliente() != null ? chamado.getCliente().getId() : null,
                chamado.getCliente() != null ? chamado.getCliente().getNome() : "Queda geral no bairro",
                chamado.getBairro(),
                chamado.getPrioridade(),
                chamado.getSituacao(),
                chamado.getPrazoEm(),
                chamado.estaAtrasado(),
                chamado.getCriadoPor() != null ? chamado.getCriadoPor().getNome() : "Monitoramento automático",
                chamado.getCriadoEm(),
                chamado.getResolvidoEm()
        );
    }
}
