package com.hubnet.cliente;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ClienteResponse(
        Long id,
        String nome,
        String documento,
        String telefone,
        String endereco,
        String bairro,
        Long planoId,
        String planoNome,
        Integer velocidadeMbps,
        BigDecimal valorMensal,
        SituacaoConexao situacaoConexao,
        LocalDateTime criadoEm
) {
    public static ClienteResponse from(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getDocumento(),
                cliente.getTelefone(),
                cliente.getEndereco(),
                cliente.getBairro(),
                cliente.getPlano().getId(),
                cliente.getPlano().getNome(),
                cliente.getPlano().getVelocidadeMbps(),
                cliente.getPlano().getValorMensal(),
                cliente.getSituacaoConexao(),
                cliente.getCriadoEm()
        );
    }
}
