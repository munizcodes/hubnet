package com.hubnet.chamado;

public enum PrioridadeChamado {
    BAIXA(48),
    MEDIA(24),
    ALTA(6),
    CRITICA(2);

    private final int prazoPadraoHoras;

    PrioridadeChamado(int prazoPadraoHoras) {
        this.prazoPadraoHoras = prazoPadraoHoras;
    }

    public int getPrazoPadraoHoras() {
        return prazoPadraoHoras;
    }
}
