package com.hubnet.painel;

import java.util.List;

public record PainelResponse(
        long chamadosAbertos,
        long chamadosAtrasados,
        long chamadosResolvidos,
        double tempoMedioSolucaoHoras,
        long alertasAtivos,
        List<ItemGrafico> chamadosPorSituacao,
        List<ItemGrafico> bairrosComMaisQuedas
) {
    public record ItemGrafico(String label, long quantidade) {
    }
}
