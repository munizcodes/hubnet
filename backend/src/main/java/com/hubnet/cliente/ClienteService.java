package com.hubnet.cliente;

import com.hubnet.common.RecursoNaoEncontradoException;
import com.hubnet.common.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PlanoRepository planoRepository;

    public ClienteService(ClienteRepository clienteRepository, PlanoRepository planoRepository) {
        this.clienteRepository = clienteRepository;
        this.planoRepository = planoRepository;
    }

    @Transactional(readOnly = true)
    public List<Plano> listarPlanos() {
        return planoRepository.findAllByOrderByVelocidadeMbpsAsc();
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar(String busca, String bairro, SituacaoConexao situacao) {
        String buscaNorm = busca == null ? "" : busca.trim().toLowerCase();
        String bairroNorm = bairro == null ? "" : bairro.trim().toLowerCase();

        return clienteRepository.findAllByOrderByNomeAsc().stream()
                .filter(c -> buscaNorm.isEmpty()
                        || c.getNome().toLowerCase().contains(buscaNorm)
                        || c.getDocumento().toLowerCase().contains(buscaNorm)
                        || c.getEndereco().toLowerCase().contains(buscaNorm))
                .filter(c -> bairroNorm.isEmpty() || c.getBairro().equalsIgnoreCase(bairroNorm))
                .filter(c -> situacao == null || c.getSituacaoConexao() == situacao)
                .map(ClienteResponse::from)
                .toList();
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest request) {
        String documento = request.documento().trim();
        if (clienteRepository.existsByDocumentoIgnoreCase(documento)) {
            throw new RegraNegocioException("Já existe um cliente cadastrado com este documento.");
        }

        Plano plano = planoRepository.findById(request.planoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano selecionado não encontrado."));

        Cliente cliente = new Cliente();
        aplicarDados(cliente, request, plano);
        return ClienteResponse.from(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));

        String documento = request.documento().trim();
        if (clienteRepository.existsByDocumentoIgnoreCaseAndIdNot(documento, id)) {
            throw new RegraNegocioException("Já existe outro cliente com este documento.");
        }

        Plano plano = planoRepository.findById(request.planoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano selecionado não encontrado."));

        aplicarDados(cliente, request, plano);
        return ClienteResponse.from(clienteRepository.save(cliente));
    }

    private void aplicarDados(Cliente cliente, ClienteRequest request, Plano plano) {
        cliente.setNome(request.nome().trim());
        cliente.setDocumento(request.documento().trim());
        cliente.setTelefone(request.telefone().trim());
        cliente.setEndereco(request.endereco().trim());
        cliente.setBairro(request.bairro().trim());
        cliente.setPlano(plano);
        cliente.setSituacaoConexao(request.situacaoConexao());
    }
}
