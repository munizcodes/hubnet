package com.hubnet.visita;

import com.hubnet.chamado.Chamado;
import com.hubnet.cliente.Cliente;

import java.time.LocalDateTime;

public record VisitaResponse(
        Long id,
        Long chamadoId,
        String chamadoTitulo,
        String chamadoDescricao,
        String bairro,
        String clienteNome,
        String clienteEndereco,
        String clienteTelefone,
        Long tecnicoId,
        String tecnicoNome,
        LocalDateTime inicioPrevisto,
        LocalDateTime fimPrevisto,
        SituacaoVisita situacao,
        LocalDateTime iniciadaEm,
        LocalDateTime concluidaEm,
        String solucao
) {
    public static VisitaResponse from(Visita visita) {
        Chamado chamado = visita.getChamado();
        Cliente cliente = chamado.getCliente();
        return new VisitaResponse(
                visita.getId(),
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getDescricao(),
                chamado.getBairro(),
                cliente != null ? cliente.getNome() : "Queda geral no bairro",
                cliente != null ? cliente.getEndereco() : "Rede do bairro " + chamado.getBairro(),
                cliente != null ? cliente.getTelefone() : "-",
                visita.getTecnico().getId(),
                visita.getTecnico().getNome(),
                visita.getInicioPrevisto(),
                visita.getFimPrevisto(),
                visita.getSituacao(),
                visita.getIniciadaEm(),
                visita.getConcluidaEm(),
                visita.getSolucao()
        );
    }
}
