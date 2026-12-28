package com.hubnet.config;

import com.hubnet.alerta.AlertaQueda;
import com.hubnet.alerta.AlertaQuedaRepository;
import com.hubnet.alerta.SituacaoAlerta;
import com.hubnet.chamado.Chamado;
import com.hubnet.chamado.ChamadoComentario;
import com.hubnet.chamado.ChamadoComentarioRepository;
import com.hubnet.chamado.ChamadoHistorico;
import com.hubnet.chamado.ChamadoHistoricoRepository;
import com.hubnet.chamado.ChamadoRepository;
import com.hubnet.chamado.PrioridadeChamado;
import com.hubnet.chamado.SituacaoChamado;
import com.hubnet.chamado.TipoChamado;
import com.hubnet.cliente.Cliente;
import com.hubnet.cliente.ClienteRepository;
import com.hubnet.cliente.Plano;
import com.hubnet.cliente.PlanoRepository;
import com.hubnet.cliente.SituacaoConexao;
import com.hubnet.usuario.PerfilUsuario;
import com.hubnet.usuario.Usuario;
import com.hubnet.usuario.UsuarioRepository;
import com.hubnet.visita.SituacaoVisita;
import com.hubnet.visita.Visita;
import com.hubnet.visita.VisitaRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@Profile("!test")
public class DadosExemploConfig {

    @Bean
    @Order(2)
    ApplicationRunner carregarDadosFicticios(
            UsuarioRepository usuarioRepository,
            PlanoRepository planoRepository,
            ClienteRepository clienteRepository,
            ChamadoRepository chamadoRepository,
            ChamadoHistoricoRepository historicoRepository,
            ChamadoComentarioRepository comentarioRepository,
            VisitaRepository visitaRepository,
            AlertaQuedaRepository alertaRepository
    ) {
        return args -> {
            if (clienteRepository.count() > 0) {
                return;
            }

            List<Plano> planos = planoRepository.findAllByOrderByVelocidadeMbpsAsc();
            if (planos.isEmpty()) {
                return;
            }

            Usuario atendente = usuarioRepository.findByEmailIgnoreCase("atendente@hubnet.local").orElse(null);
            Usuario tecnico = usuarioRepository.findByPerfilAndAtivoTrueOrderByNomeAsc(PerfilUsuario.TECNICO)
                    .stream()
                    .findFirst()
                    .orElse(null);

            Cliente c1 = criarCliente("Marina Fictícia Oliveira", "CLI-1001", "(11) 90000-0101", "Rua das Acácias, 120", "Jardim Aurora", planos.get(1), SituacaoConexao.OFFLINE);
            Cliente c2 = criarCliente("Diego Fictício Santos", "CLI-1002", "(11) 90000-0102", "Rua das Acácias, 148", "Jardim Aurora", planos.get(2), SituacaoConexao.ATIVA);
            Cliente c3 = criarCliente("Beatriz Fictícia Costa", "CLI-1003", "(11) 90000-0103", "Av. Horizonte, 85", "Jardim Aurora", planos.get(0), SituacaoConexao.ATIVA);
            Cliente c4 = criarCliente("Gustavo Fictício Rocha", "CLI-1004", "(11) 90000-0104", "Rua da Estação, 310", "Centro", planos.get(3), SituacaoConexao.ATIVA);
            Cliente c5 = criarCliente("Camila Fictícia Ferreira", "CLI-1005", "(11) 90000-0105", "Rua do Comércio, 42", "Centro", planos.get(1), SituacaoConexao.ATIVA);
            Cliente c6 = criarCliente("Thiago Fictício Almeida", "CLI-1006", "(11) 90000-0106", "Rua das Palmeiras, 215", "Vila Nova", planos.get(2), SituacaoConexao.SUSPENSA);
            Cliente c7 = criarCliente("Larissa Fictícia Mendes", "CLI-1007", "(11) 90000-0107", "Rua das Palmeiras, 240", "Vila Nova", planos.get(0), SituacaoConexao.ATIVA);
            Cliente c8 = criarCliente("Renato Fictício Dias", "CLI-1008", "(11) 90000-0108", "Rua dos Ipês, 77", "Vila Nova", planos.get(1), SituacaoConexao.ATIVA);
            clienteRepository.saveAll(List.of(c1, c2, c3, c4, c5, c6, c7, c8));

            LocalDateTime agora = LocalDateTime.now();

            // Chamado atrasado
            Chamado ch1 = new Chamado();
            ch1.setTitulo("Sem sinal óptico no roteador");
            ch1.setDescricao("Cliente relata luz LOS piscando em vermelho após chuva forte.");
            ch1.setTipo(TipoChamado.INDIVIDUAL);
            ch1.setCliente(c1);
            ch1.setBairro(c1.getBairro());
            ch1.setPrioridade(PrioridadeChamado.ALTA);
            ch1.setSituacao(SituacaoChamado.ABERTO);
            ch1.setCriadoPor(atendente);
            ch1.setCriadoEm(agora.minusHours(10));
            ch1.setPrazoEm(agora.minusHours(4));
            ch1 = chamadoRepository.save(ch1);
            historicoRepository.save(new ChamadoHistorico(ch1, atendente, "Chamado aberto com prioridade ALTA."));
            if (atendente != null) {
                comentarioRepository.save(new ChamadoComentario(ch1, atendente, "Cliente informou que estará em casa no período da tarde."));
            }

            // Chamado em andamento com visita agendada
            Chamado ch2 = new Chamado();
            ch2.setTitulo("Oscilação na velocidade de download");
            ch2.setDescricao("Velocidade abaixo do plano contratado durante a noite.");
            ch2.setTipo(TipoChamado.INDIVIDUAL);
            ch2.setCliente(c4);
            ch2.setBairro(c4.getBairro());
            ch2.setPrioridade(PrioridadeChamado.MEDIA);
            ch2.setSituacao(SituacaoChamado.EM_ANDAMENTO);
            ch2.setCriadoPor(atendente);
            ch2.setCriadoEm(agora.minusHours(5));
            ch2.setPrazoEm(agora.plusHours(19));
            ch2 = chamadoRepository.save(ch2);
            historicoRepository.save(new ChamadoHistorico(ch2, atendente, "Chamado aberto com prioridade MEDIA."));

            // Chamados resolvidos para compor o tempo médio de solução no painel
            Chamado ch3 = new Chamado();
            ch3.setTitulo("Troca de fonte do equipamento ONU");
            ch3.setDescricao("Equipamento desligando sozinho.");
            ch3.setTipo(TipoChamado.INDIVIDUAL);
            ch3.setCliente(c7);
            ch3.setBairro(c7.getBairro());
            ch3.setPrioridade(PrioridadeChamado.MEDIA);
            ch3.setSituacao(SituacaoChamado.RESOLVIDO);
            ch3.setCriadoPor(atendente);
            ch3.setCriadoEm(agora.minusDays(2).minusHours(4));
            ch3.setPrazoEm(agora.minusDays(1));
            ch3.setResolvidoEm(agora.minusDays(2));
            ch3 = chamadoRepository.save(ch3);
            historicoRepository.save(new ChamadoHistorico(ch3, tecnico, "Fonte substituída e conexão estabilizada."));

            Chamado ch4 = new Chamado();
            ch4.setTitulo("Queda geral no bairro Jardim Aurora");
            ch4.setDescricao("Monitoramento detectou 3 conexões fora do ar em menos de 10 minutos no bairro Jardim Aurora.");
            ch4.setTipo(TipoChamado.QUEDA_GERAL);
            ch4.setBairro("Jardim Aurora");
            ch4.setPrioridade(PrioridadeChamado.CRITICA);
            ch4.setSituacao(SituacaoChamado.RESOLVIDO);
            ch4.setCriadoEm(agora.minusDays(1).minusHours(2));
            ch4.setPrazoEm(agora.minusDays(1));
            ch4.setResolvidoEm(agora.minusDays(1));
            ch4 = chamadoRepository.save(ch4);
            historicoRepository.save(new ChamadoHistorico(ch4, null, "Chamado automático aberto pelo monitoramento."));

            AlertaQueda alerta = new AlertaQueda();
            alerta.setBairro("Jardim Aurora");
            alerta.setClientesAfetados(3);
            alerta.setSituacao(SituacaoAlerta.RESOLVIDO);
            alerta.setChamado(ch4);
            alerta.setDetectadoEm(agora.minusDays(1).minusHours(2));
            alerta.setResolvidoEm(agora.minusDays(1));
            alertaRepository.save(alerta);

            if (tecnico != null) {
                Visita v1 = new Visita();
                v1.setChamado(ch2);
                v1.setTecnico(tecnico);
                v1.setInicioPrevisto(agora.plusHours(2).withMinute(0).withSecond(0).withNano(0));
                v1.setFimPrevisto(agora.plusHours(3).withMinute(0).withSecond(0).withNano(0));
                v1.setSituacao(SituacaoVisita.AGENDADA);
                visitaRepository.save(v1);

                Visita v2 = new Visita();
                v2.setChamado(ch1);
                v2.setTecnico(tecnico);
                v2.setInicioPrevisto(agora.plusHours(4).withMinute(0).withSecond(0).withNano(0));
                v2.setFimPrevisto(agora.plusHours(5).withMinute(0).withSecond(0).withNano(0));
                v2.setSituacao(SituacaoVisita.AGENDADA);
                visitaRepository.save(v2);
            }
        };
    }

    private Cliente criarCliente(
            String nome,
            String documento,
            String telefone,
            String endereco,
            String bairro,
            Plano plano,
            SituacaoConexao situacao
    ) {
        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setDocumento(documento);
        cliente.setTelefone(telefone);
        cliente.setEndereco(endereco);
        cliente.setBairro(bairro);
        cliente.setPlano(plano);
        cliente.setSituacaoConexao(situacao);
        return cliente;
    }
}
