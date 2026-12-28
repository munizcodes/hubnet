package com.hubnet.chamado;

public enum SituacaoChamado {
    ABERTO,
    EM_ANDAMENTO,
    RESOLVIDO,
    CANCELADO;

    public boolean estaFinalizado() {
        return this == RESOLVIDO || this == CANCELADO;
    }
}
