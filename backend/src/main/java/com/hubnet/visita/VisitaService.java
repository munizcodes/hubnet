package com.hubnet.visita;

import com.hubnet.chamado.Chamado;
import com.hubnet.chamado.ChamadoRepository;
import com.hubnet.chamado.ChamadoService;
import com.hubnet.chamado.SituacaoChamado;
import com.hubnet.cliente.Cliente;
import com.hubnet.cliente.ClienteRepository;
import com.hubnet.cliente.SituacaoConexao;
import com.hubnet.common.RecursoNaoEncontradoException;
import com.hubnet.common.RegraNegocioException;
import com.hubnet.usuario.PerfilUsuario;
import com.hubnet.usuario.Usuario;
import com.hubnet.usuario.UsuarioRepository;
import com.hubnet.usuario.UsuarioResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VisitaService {

    private final VisitaRepository visitaRepository;
    private final ChamadoRepository chamadoRepository;
    private final ChamadoService chamadoService;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;

    public VisitaService(
            VisitaRepository visitaRepository,
            ChamadoRepository chamadoRepository,
            ChamadoService chamadoService,
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository
    ) {
        this.visitaRepository = visitaRepository;
        this.chamadoRepository = chamadoRepository;
        this.chamadoService = chamadoService;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTecnicosAtivos() {
        return usuarioRepository.findByPerfilAndAtivoTrueOrderByNomeAsc(PerfilUsuario.TECNICO)
                .stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VisitaResponse> listarAgenda(LocalDate data, Long tecnicoId) {
        return visitaRepository.findAllByOrderByInicioPrevistoAsc().stream()
                .filter(v -> data == null || v.getInicioPrevisto().toLocalDate().equals(data))
                .filter(v -> tecnicoId == null || v.getTecnico().getId().equals(tecnicoId))
                .map(VisitaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VisitaResponse> listarMinhasVisitas(Long tecnicoId) {
        return visitaRepository.findByTecnicoIdOrderByInicioPrevistoAsc(tecnicoId)
                .stream()
                .map(VisitaResponse::from)
                .toList();
    }

    @Transactional
    public VisitaResponse agendar(AgendarVisitaRequest request, Long usuarioAgendadorId) {
        Chamado chamado = chamadoService.buscarChamadoOuFalhar(request.chamadoId());
        if (chamado.getSituacao().estaFinalizado()) {
            throw new RegraNegocioException("Não é possível agendar visita para um chamado já finalizado.");
        }

        Usuario tecnico = usuarioRepository.findById(request.tecnicoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Técnico selecionado não encontrado."));
        if (tecnico.getPerfil() != PerfilUsuario.TECNICO || !tecnico.isAtivo()) {
            throw new RegraNegocioException("Selecione um técnico ativo para a visita.");
        }

        LocalDateTime inicio = request.inicioPrevisto();
        LocalDateTime fim = request.fimPrevisto() != null ? request.fimPrevisto() : inicio.plusHours(1);
        if (!fim.isAfter(inicio)) {
            throw new RegraNegocioException("O horário de término deve ser posterior ao início da visita.");
        }

        if (visitaRepository.existeConflitoHorario(tecnico.getId(), inicio, fim)) {
            throw new RegraNegocioException("Este técnico já possui uma visita agendada nesse horário.");
        }

        Visita visita = new Visita();
        visita.setChamado(chamado);
        visita.setTecnico(tecnico);
        visita.setInicioPrevisto(inicio);
        visita.setFimPrevisto(fim);
        visita.setSituacao(SituacaoVisita.AGENDADA);
        Visita salva = visitaRepository.save(visita);

        Usuario agendador = usuarioRepository.findById(usuarioAgendadorId).orElse(null);
        if (chamado.getSituacao() == SituacaoChamado.ABERTO) {
            chamado.setSituacao(SituacaoChamado.EM_ANDAMENTO);
            chamadoRepository.save(chamado);
        }
        chamadoService.registrarHistorico(
                chamado,
                agendador,
                "Visita agendada para " + tecnico.getNome() + " em " + inicio + "."
        );

        return VisitaResponse.from(salva);
    }

    @Transactional
    public VisitaResponse iniciar(Long visitaId, Long tecnicoId) {
        Visita visita = buscarVisitaDoTecnico(visitaId, tecnicoId);
        if (visita.getSituacao() != SituacaoVisita.AGENDADA) {
            throw new RegraNegocioException("Apenas visitas agendadas podem ser iniciadas.");
        }

        visita.setSituacao(SituacaoVisita.EM_ATENDIMENTO);
        visita.setIniciadaEm(LocalDateTime.now());
        Visita salva = visitaRepository.save(visita);

        Chamado chamado = visita.getChamado();
        if (chamado.getSituacao() == SituacaoChamado.ABERTO) {
            chamado.setSituacao(SituacaoChamado.EM_ANDAMENTO);
            chamadoRepository.save(chamado);
        }
        chamadoService.registrarHistorico(
                chamado,
                visita.getTecnico(),
                "Técnico " + visita.getTecnico().getNome() + " iniciou o atendimento em campo."
        );

        return VisitaResponse.from(salva);
    }

    @Transactional
    public VisitaResponse concluir(Long visitaId, ConcluirVisitaRequest request, Long tecnicoId) {
        Visita visita = buscarVisitaDoTecnico(visitaId, tecnicoId);
        if (visita.getSituacao() != SituacaoVisita.EM_ATENDIMENTO) {
            throw new RegraNegocioException("Inicie a visita antes de registrar a conclusão.");
        }

        LocalDateTime agora = LocalDateTime.now();
        visita.setSituacao(SituacaoVisita.CONCLUIDA);
        visita.setConcluidaEm(agora);
        visita.setSolucao(request.solucao().trim());
        Visita salva = visitaRepository.save(visita);

        Chamado chamado = visita.getChamado();
        chamado.setSituacao(SituacaoChamado.RESOLVIDO);
        chamado.setResolvidoEm(agora);
        chamadoRepository.save(chamado);

        Cliente cliente = chamado.getCliente();
        if (cliente != null && cliente.getSituacaoConexao() == SituacaoConexao.OFFLINE) {
            cliente.setSituacaoConexao(SituacaoConexao.ATIVA);
            clienteRepository.save(cliente);
        }

        chamadoService.registrarHistorico(
                chamado,
                visita.getTecnico(),
                "Visita concluída. Solução: " + visita.getSolucao()
        );

        return VisitaResponse.from(salva);
    }

    @Transactional
    public VisitaResponse cancelar(Long visitaId, Long usuarioId) {
        Visita visita = visitaRepository.findById(visitaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Visita não encontrada."));
        if (visita.getSituacao() == SituacaoVisita.CONCLUIDA) {
            throw new RegraNegocioException("Não é possível cancelar uma visita já concluída.");
        }

        visita.setSituacao(SituacaoVisita.CANCELADA);
        Visita salva = visitaRepository.save(visita);
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        chamadoService.registrarHistorico(visita.getChamado(), usuario, "Visita técnica cancelada.");
        return VisitaResponse.from(salva);
    }

    private Visita buscarVisitaDoTecnico(Long visitaId, Long tecnicoId) {
        Visita visita = visitaRepository.findById(visitaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Visita não encontrada."));
        if (!visita.getTecnico().getId().equals(tecnicoId)) {
            throw new AccessDeniedException("Você só pode atualizar as suas próprias visitas.");
        }
        return visita;
    }
}
