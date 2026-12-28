package com.hubnet.alerta;

import com.hubnet.auth.UsuarioAutenticado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaQuedaService alertaQuedaService;
    private final String monitorUrl;

    public AlertaController(
            AlertaQuedaService alertaQuedaService,
            @Value("${app.monitor.url:http://monitor:5000}") String monitorUrl
    ) {
        this.alertaQuedaService = alertaQuedaService;
        this.monitorUrl = monitorUrl;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public List<AlertaQuedaResponse> listar() {
        return alertaQuedaService.listarTodos();
    }

    @PatchMapping("/{id}/resolver")
    @PreAuthorize("hasRole('ADMIN')")
    public AlertaQuedaResponse resolver(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return alertaQuedaService.resolver(id, usuario.getId());
    }

    @PostMapping("/simular")
    @PreAuthorize("hasRole('ADMIN')")
    public AlertaQuedaResponse simularQueda(@Valid @RequestBody SimularQuedaRequest request) {
        // Aciona o serviço Python de monitoramento; se não estiver acessível localmente, aplica fallback direto
        try {
            RestClient client = RestClient.builder().baseUrl(monitorUrl).build();
            client.post()
                    .uri("/simular-queda")
                    .body(Map.of("bairro", request.bairro(), "quantidade", request.quantidade()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ignored) {
            return alertaQuedaService.registrarQuedaGeral(
                    new RegistrarQuedaRequest(request.bairro(), request.quantidade(), List.of())
            );
        }

        return alertaQuedaService.listarTodos().stream()
                .filter(a -> a.bairro().equalsIgnoreCase(request.bairro().trim()) && a.situacao() == SituacaoAlerta.ATIVO)
                .findFirst()
                .orElseGet(() -> alertaQuedaService.registrarQuedaGeral(
                        new RegistrarQuedaRequest(request.bairro(), request.quantidade(), List.of())
                ));
    }

    public record SimularQuedaRequest(
            @NotBlank(message = "Informe o bairro para simular.")
            String bairro,

            @Min(value = 3, message = "Informe pelo menos 3 clientes para simular queda geral.")
            int quantidade
    ) {
    }
}
