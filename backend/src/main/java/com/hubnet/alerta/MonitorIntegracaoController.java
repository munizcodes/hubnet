package com.hubnet.alerta;

import com.hubnet.cliente.ClienteRepository;
import com.hubnet.common.ErroApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/integracao/monitor")
public class MonitorIntegracaoController {

    private final AlertaQuedaService alertaQuedaService;
    private final ClienteRepository clienteRepository;
    private final String monitorApiKey;

    public MonitorIntegracaoController(
            AlertaQuedaService alertaQuedaService,
            ClienteRepository clienteRepository,
            @Value("${app.monitor.api-key}") String monitorApiKey
    ) {
        this.alertaQuedaService = alertaQuedaService;
        this.clienteRepository = clienteRepository;
        this.monitorApiKey = monitorApiKey;
    }

    @GetMapping("/clientes")
    public ResponseEntity<?> listarClientesParaMonitor(
            @RequestHeader(value = "X-Monitor-Key", required = false) String chave
    ) {
        if (!chaveValida(chave)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErroApiResponse.simples("Chave de monitoramento inválida."));
        }

        List<Map<String, Object>> resumo = clienteRepository.findAllByOrderByNomeAsc().stream()
                .map(c -> Map.<String, Object>of(
                        "id", c.getId(),
                        "nome", c.getNome(),
                        "bairro", c.getBairro(),
                        "situacaoConexao", c.getSituacaoConexao().name()
                ))
                .toList();
        return ResponseEntity.ok(resumo);
    }

    @PostMapping("/quedas")
    public ResponseEntity<?> registrarQueda(
            @RequestHeader(value = "X-Monitor-Key", required = false) String chave,
            @Valid @RequestBody RegistrarQuedaRequest request
    ) {
        if (!chaveValida(chave)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ErroApiResponse.simples("Chave de monitoramento inválida."));
        }

        AlertaQuedaResponse response = alertaQuedaService.registrarQuedaGeral(request);
        HttpStatus status = response.alertaJaExistia() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(response);
    }

    private boolean chaveValida(String chave) {
        return chave != null && !chave.isBlank() && chave.equals(monitorApiKey);
    }
}
