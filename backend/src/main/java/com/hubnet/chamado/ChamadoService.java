package com.hubnet.chamado;

import com.hubnet.cliente.Cliente;
import com.hubnet.cliente.ClienteRepository;
import com.hubnet.common.RecursoNaoEncontradoException;
import com.hubnet.common.RegraNegocioException;
import com.hubnet.usuario.Usuario;
import com.hubnet.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final ChamadoHistoricoRepository historicoRepository;
    private final ChamadoComentarioRepository comentarioRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public ChamadoService(
            ChamadoRepository chamadoRepository,
            ChamadoHistoricoRepository historicoRepository,
            ChamadoComentarioRepository comentarioRepository,
            ClienteRepository clienteRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.chamadoRepository = chamadoRepository;
        this.historicoRepository = historicoRepository;
        this.comentarioRepository = comentarioRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<ChamadoResumoResponse> listar(
            SituacaoChamado situacao,
            PrioridadeChamado prioridade,
            String bairro,
            Boolean somenteAtrasados
    ) {
        String bairroNorm = bairro == null ? "" : bairro.trim().toLowerCase();

        return chamadoRepository.findAllByOrderByCriadoEmDesc().stream()
                .filter(c -> situacao == null || c.getSituacao() == situacao)
                .filter(c -> prioridade == null || c.getPrioridade() == prioridade)
                .filter(c -> bairroNorm.isEmpty() || c.getBairro().equalsIgnoreCase(bairroNorm))
                .filter(c -> !Boolean.TRUE.equals(somenteAtrasados) || c.estaAtrasado())
                .sorted(Comparator.comparing(Chamado::estaAtrasado).reversed()
                        .thenComparing(Chamado::getCriadoEm, Comparator.reverseOrder()))
                .map(ChamadoResumoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChamadoDetalheResponse buscarDetalhe(Long id) {
        Chamado chamado = buscarChamadoOuFalhar(id);
        List<HistoricoResponse> historico = historicoRepository.findByChamadoIdOrderByCriadoEmDesc(id)
                .stream()
                .map(HistoricoResponse::from)
                .toList();
        List<ComentarioResponse> comentarios = comentarioRepository.findByChamadoIdOrderByCriadoEmAsc(id)
                .stream()
                .map(ComentarioResponse::from)
                .toList();

        return new ChamadoDetalheResponse(ChamadoResumoResponse.from(chamado), historico, comentarios);
    }

    @Transactional
    public ChamadoResumoResponse criar(CriarChamadoRequest request, Long usuarioId) {
        Usuario criador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

        Chamado chamado = new Chamado();
        chamado.setTitulo(request.titulo().trim());
        chamado.setDescricao(request.descricao().trim());
        chamado.setPrioridade(request.prioridade());
        chamado.setSituacao(SituacaoChamado.ABERTO);
        chamado.setCriadoPor(criador);

        if (request.clienteId() != null) {
            Cliente cliente = clienteRepository.findById(request.clienteId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente selecionado não encontrado."));
            chamado.setTipo(TipoChamado.INDIVIDUAL);
            chamado.setCliente(cliente);
            chamado.setBairro(cliente.getBairro());
        } else {
            if (request.bairro() == null || request.bairro().isBlank()) {
                throw new RegraNegocioException("Selecione um cliente ou informe o bairro do chamado.");
            }
            chamado.setTipo(TipoChamado.QUEDA_GERAL);
            chamado.setBairro(request.bairro().trim());
        }

        LocalDateTime prazo = request.prazoEm() != null
                ? request.prazoEm()
                : LocalDateTime.now().plusHours(request.prioridade().getPrazoPadraoHoras());
        chamado.setPrazoEm(prazo);

        Chamado salvo = chamadoRepository.save(chamado);
        registrarHistorico(salvo, criador, "Chamado aberto com prioridade " + salvo.getPrioridade() + ".");
        return ChamadoResumoResponse.from(salvo);
    }

    @Transactional
    public ChamadoResumoResponse atualizar(Long id, AtualizarChamadoRequest request, Long usuarioId) {
        Chamado chamado = buscarChamadoOuFalhar(id);
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

        if (request.situacao() != null && request.situacao() != chamado.getSituacao()) {
            SituacaoChamado anterior = chamado.getSituacao();
            chamado.setSituacao(request.situacao());
            if (request.situacao() == SituacaoChamado.RESOLVIDO) {
                chamado.setResolvidoEm(LocalDateTime.now());
            } else if (anterior == SituacaoChamado.RESOLVIDO) {
                chamado.setResolvidoEm(null);
            }
            registrarHistorico(chamado, usuario, "Situação alterada de " + anterior + " para " + request.situacao() + ".");
        }

        if (request.prioridade() != null && request.prioridade() != chamado.getPrioridade()) {
            PrioridadeChamado anterior = chamado.getPrioridade();
            chamado.setPrioridade(request.prioridade());
            registrarHistorico(chamado, usuario, "Prioridade alterada de " + anterior + " para " + request.prioridade() + ".");
        }

        if (request.prazoEm() != null && !request.prazoEm().equals(chamado.getPrazoEm())) {
            chamado.setPrazoEm(request.prazoEm());
            registrarHistorico(chamado, usuario, "Prazo de atendimento atualizado.");
        }

        return ChamadoResumoResponse.from(chamadoRepository.save(chamado));
    }

    @Transactional
    public ComentarioResponse adicionarComentario(Long chamadoId, CriarComentarioRequest request, Long usuarioId) {
        Chamado chamado = buscarChamadoOuFalhar(chamadoId);
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

        ChamadoComentario salvo = comentarioRepository.save(
                new ChamadoComentario(chamado, usuario, request.mensagem().trim())
        );
        registrarHistorico(chamado, usuario, "Adicionou um comentário ao chamado.");
        return ComentarioResponse.from(salvo);
    }

    @Transactional
    public void registrarHistorico(Chamado chamado, Usuario usuario, String descricao) {
        historicoRepository.save(new ChamadoHistorico(chamado, usuario, descricao));
    }

    public Chamado buscarChamadoOuFalhar(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado."));
    }
}
