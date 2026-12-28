package com.hubnet.alerta;

import com.hubnet.chamado.Chamado;
import com.hubnet.chamado.ChamadoRepository;
import com.hubnet.chamado.ChamadoService;
import com.hubnet.chamado.PrioridadeChamado;
import com.hubnet.chamado.SituacaoChamado;
import com.hubnet.chamado.TipoChamado;
import com.hubnet.cliente.Cliente;
import com.hubnet.cliente.ClienteRepository;
import com.hubnet.cliente.SituacaoConexao;
import com.hubnet.common.RecursoNaoEncontradoException;
import com.hubnet.usuario.Usuario;
import com.hubnet.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AlertaQuedaService {

    private final AlertaQuedaRepository alertaRepository;
    private final ChamadoRepository chamadoRepository;
    private final ChamadoService chamadoService;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public AlertaQuedaService(
            AlertaQuedaRepository alertaRepository,
            ChamadoRepository chamadoRepository,
            ChamadoService chamadoService,
            ClienteRepository clienteRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.alertaRepository = alertaRepository;
        this.chamadoRepository = chamadoRepository;
        this.chamadoService = chamadoService;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<AlertaQuedaResponse> listarTodos() {
        return alertaRepository.findAllByOrderByDetectadoEmDesc()
                .stream()
                .map(a -> AlertaQuedaResponse.from(a, false))
                .toList();
    }

    @Transactional
    public AlertaQuedaResponse registrarQuedaGeral(RegistrarQuedaRequest request) {
        String bairro = request.bairro().trim();
        atualizarClientesOffline(bairro, request.clientesIds());

        Optional<AlertaQueda> alertaAtivo = alertaRepository.findFirstByBairroIgnoreCaseAndSituacao(
                bairro,
                SituacaoAlerta.ATIVO
        );
        if (alertaAtivo.isPresent()) {
            AlertaQueda existente = alertaAtivo.get();
            if (request.clientesAfetados() > existente.getClientesAfetados()) {
                existente.setClientesAfetados(request.clientesAfetados());
                alertaRepository.save(existente);
            }
            return AlertaQuedaResponse.from(existente, true);
        }

        // Garante que nunca exista mais de um chamado aberto de queda geral para o mesmo bairro
        Chamado chamado = chamadoRepository.findFirstByTipoAndBairroIgnoreCaseAndSituacaoIn(
                TipoChamado.QUEDA_GERAL,
                bairro,
                List.of(SituacaoChamado.ABERTO, SituacaoChamado.EM_ANDAMENTO)
        ).orElseGet(() -> criarChamadoQuedaGeral(bairro, request.clientesAfetados()));

        AlertaQueda novoAlerta = new AlertaQueda();
        novoAlerta.setBairro(bairro);
        novoAlerta.setClientesAfetados(request.clientesAfetados());
        novoAlerta.setSituacao(SituacaoAlerta.ATIVO);
        novoAlerta.setChamado(chamado);
        AlertaQueda salvo = alertaRepository.save(novoAlerta);

        return AlertaQuedaResponse.from(salvo, false);
    }

    @Transactional
    public AlertaQuedaResponse resolver(Long alertaId, Long usuarioId) {
        AlertaQueda alerta = alertaRepository.findById(alertaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Alerta de queda não encontrado."));

        if (alerta.getSituacao() == SituacaoAlerta.RESOLVIDO) {
            return AlertaQuedaResponse.from(alerta, false);
        }

        LocalDateTime agora = LocalDateTime.now();
        alerta.setSituacao(SituacaoAlerta.RESOLVIDO);
        alerta.setResolvidoEm(agora);
        AlertaQueda salvo = alertaRepository.save(alerta);

        List<Cliente> clientesBairro = clienteRepository.findByBairroIgnoreCaseOrderByNomeAsc(alerta.getBairro());
        for (Cliente cliente : clientesBairro) {
            if (cliente.getSituacaoConexao() == SituacaoConexao.OFFLINE) {
                cliente.setSituacaoConexao(SituacaoConexao.ATIVA);
            }
        }
        clienteRepository.saveAll(clientesBairro);

        Chamado chamado = alerta.getChamado();
        if (!chamado.getSituacao().estaFinalizado()) {
            chamado.setSituacao(SituacaoChamado.RESOLVIDO);
            chamado.setResolvidoEm(agora);
            chamadoRepository.save(chamado);
            Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
            chamadoService.registrarHistorico(chamado, usuario, "Alerta de queda geral encerrado e sinal restabelecido.");
        }

        return AlertaQuedaResponse.from(salvo, false);
    }

    private Chamado criarChamadoQuedaGeral(String bairro, int clientesAfetados) {
        Chamado chamado = new Chamado();
        chamado.setTitulo("Queda geral no bairro " + bairro);
        chamado.setDescricao(
                "Monitoramento detectou " + clientesAfetados
                        + " conexões fora do ar em menos de 10 minutos no bairro " + bairro + "."
        );
        chamado.setTipo(TipoChamado.QUEDA_GERAL);
        chamado.setBairro(bairro);
        chamado.setPrioridade(PrioridadeChamado.CRITICA);
        chamado.setSituacao(SituacaoChamado.ABERTO);
        chamado.setPrazoEm(LocalDateTime.now().plusHours(PrioridadeChamado.CRITICA.getPrazoPadraoHoras()));
        Chamado salvo = chamadoRepository.save(chamado);

        chamadoService.registrarHistorico(
                salvo,
                null,
                "Chamado automático aberto pelo monitoramento (" + clientesAfetados + " clientes sem sinal)."
        );
        return salvo;
    }

    private void atualizarClientesOffline(String bairro, List<Long> clientesIds) {
        if (clientesIds != null && !clientesIds.isEmpty()) {
            List<Cliente> afetados = clienteRepository.findAllById(clientesIds);
            for (Cliente c : afetados) {
                c.setSituacaoConexao(SituacaoConexao.OFFLINE);
            }
            clienteRepository.saveAll(afetados);
            return;
        }

        List<Cliente> doBairro = clienteRepository.findByBairroIgnoreCaseOrderByNomeAsc(bairro);
        for (Cliente c : doBairro) {
            if (c.getSituacaoConexao() == SituacaoConexao.ATIVA) {
                c.setSituacaoConexao(SituacaoConexao.OFFLINE);
            }
        }
        clienteRepository.saveAll(doBairro);
    }
}
