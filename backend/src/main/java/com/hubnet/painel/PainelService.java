package com.hubnet.painel;

import com.hubnet.alerta.AlertaQueda;
import com.hubnet.alerta.AlertaQuedaRepository;
import com.hubnet.alerta.SituacaoAlerta;
import com.hubnet.chamado.Chamado;
import com.hubnet.chamado.ChamadoRepository;
import com.hubnet.chamado.SituacaoChamado;
import com.hubnet.chamado.TipoChamado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PainelService {

    private static final DateTimeFormatter FORMATADOR_CSV = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ChamadoRepository chamadoRepository;
    private final AlertaQuedaRepository alertaRepository;

    public PainelService(ChamadoRepository chamadoRepository, AlertaQuedaRepository alertaRepository) {
        this.chamadoRepository = chamadoRepository;
        this.alertaRepository = alertaRepository;
    }

    @Transactional(readOnly = true)
    public PainelResponse obterResumo(LocalDate dataInicio, LocalDate dataFim) {
        LocalDate fimEfetivo = dataFim != null ? dataFim : LocalDate.now();
        LocalDate inicioEfetivo = dataInicio != null ? dataInicio : fimEfetivo.minusDays(30);

        LocalDateTime inicio = inicioEfetivo.atStartOfDay();
        LocalDateTime fim = fimEfetivo.atTime(LocalTime.MAX);

        List<Chamado> chamados = chamadoRepository.findByCriadoEmBetweenOrderByCriadoEmDesc(inicio, fim);
        List<AlertaQueda> alertas = alertaRepository.findByDetectadoEmBetweenOrderByDetectadoEmDesc(inicio, fim);

        long abertos = chamados.stream()
                .filter(c -> c.getSituacao() == SituacaoChamado.ABERTO || c.getSituacao() == SituacaoChamado.EM_ANDAMENTO)
                .count();
        long atrasados = chamados.stream().filter(Chamado::estaAtrasado).count();
        long resolvidos = chamados.stream().filter(c -> c.getSituacao() == SituacaoChamado.RESOLVIDO).count();

        double tempoMedioHoras = chamados.stream()
                .filter(c -> c.getSituacao() == SituacaoChamado.RESOLVIDO && c.getResolvidoEm() != null)
                .mapToDouble(c -> Duration.between(c.getCriadoEm(), c.getResolvidoEm()).toMinutes() / 60.0)
                .average()
                .orElse(0.0);
        tempoMedioHoras = Math.round(tempoMedioHoras * 10.0) / 10.0;

        long alertasAtivos = alertaRepository.findAllByOrderByDetectadoEmDesc().stream()
                .filter(a -> a.getSituacao() == SituacaoAlerta.ATIVO)
                .count();

        Map<SituacaoChamado, Long> contagemSituacao = new LinkedHashMap<>();
        contagemSituacao.put(SituacaoChamado.ABERTO, 0L);
        contagemSituacao.put(SituacaoChamado.EM_ANDAMENTO, 0L);
        contagemSituacao.put(SituacaoChamado.RESOLVIDO, 0L);
        contagemSituacao.put(SituacaoChamado.CANCELADO, 0L);
        for (Chamado c : chamados) {
            contagemSituacao.computeIfPresent(c.getSituacao(), (k, v) -> v + 1);
        }

        List<PainelResponse.ItemGrafico> porSituacao = List.of(
                new PainelResponse.ItemGrafico("Aberto", contagemSituacao.get(SituacaoChamado.ABERTO)),
                new PainelResponse.ItemGrafico("Em andamento", contagemSituacao.get(SituacaoChamado.EM_ANDAMENTO)),
                new PainelResponse.ItemGrafico("Resolvido", contagemSituacao.get(SituacaoChamado.RESOLVIDO)),
                new PainelResponse.ItemGrafico("Cancelado", contagemSituacao.get(SituacaoChamado.CANCELADO))
        );

        Map<String, Long> quedasPorBairro = new LinkedHashMap<>();
        for (AlertaQueda alerta : alertas) {
            quedasPorBairro.merge(alerta.getBairro(), 1L, Long::sum);
        }
        // Complementa com chamados do período para destacar os bairros com mais ocorrências
        for (Chamado chamado : chamados) {
            if (chamado.getTipo() == TipoChamado.INDIVIDUAL) {
                quedasPorBairro.merge(chamado.getBairro(), 1L, Long::sum);
            }
        }

        List<PainelResponse.ItemGrafico> rankingBairros = quedasPorBairro.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(6)
                .map(e -> new PainelResponse.ItemGrafico(e.getKey(), e.getValue()))
                .toList();

        return new PainelResponse(
                abertos,
                atrasados,
                resolvidos,
                tempoMedioHoras,
                alertasAtivos,
                porSituacao,
                rankingBairros
        );
    }

    @Transactional(readOnly = true)
    public String gerarRelatorioChamadosCsv(
            LocalDate dataInicio,
            LocalDate dataFim,
            SituacaoChamado situacao,
            String bairro
    ) {
        List<Chamado> chamados;
        if (dataInicio != null || dataFim != null) {
            LocalDate fimEfetivo = dataFim != null ? dataFim : LocalDate.now();
            LocalDate inicioEfetivo = dataInicio != null ? dataInicio : fimEfetivo.minusDays(30);
            chamados = chamadoRepository.findByCriadoEmBetweenOrderByCriadoEmDesc(
                    inicioEfetivo.atStartOfDay(),
                    fimEfetivo.atTime(LocalTime.MAX)
            );
        } else {
            chamados = chamadoRepository.findAllByOrderByCriadoEmDesc();
        }

        String bairroNorm = bairro == null ? "" : bairro.trim().toLowerCase();
        List<Chamado> filtrados = chamados.stream()
                .filter(c -> situacao == null || c.getSituacao() == situacao)
                .filter(c -> bairroNorm.isEmpty() || c.getBairro().equalsIgnoreCase(bairroNorm))
                .toList();

        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append("ID,Titulo,Tipo,Cliente,Bairro,Prioridade,Situacao,Atrasado,Prazo,CriadoEm,ResolvidoEm\n");

        for (Chamado c : filtrados) {
            csv.append(c.getId()).append(',')
                    .append(escaparCsv(c.getTitulo())).append(',')
                    .append(c.getTipo().name()).append(',')
                    .append(escaparCsv(c.getCliente() != null ? c.getCliente().getNome() : "Queda geral")).append(',')
                    .append(escaparCsv(c.getBairro())).append(',')
                    .append(c.getPrioridade().name()).append(',')
                    .append(c.getSituacao().name()).append(',')
                    .append(c.estaAtrasado() ? "Sim" : "Nao").append(',')
                    .append(FORMATADOR_CSV.format(c.getPrazoEm())).append(',')
                    .append(FORMATADOR_CSV.format(c.getCriadoEm())).append(',')
                    .append(c.getResolvidoEm() != null ? FORMATADOR_CSV.format(c.getResolvidoEm()) : "")
                    .append('\n');
        }
        return csv.toString();
    }

    private String escaparCsv(String valor) {
        if (valor == null) {
            return "";
        }
        String limpo = valor.replace("\r", " ").replace("\n", " ");
        if (limpo.contains(",") || limpo.contains("\"")) {
            return "\"" + limpo.replace("\"", "\"\"") + "\"";
        }
        return limpo;
    }
}
