package com.hubnet.visita;

import com.hubnet.auth.UsuarioAutenticado;
import com.hubnet.usuario.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/visitas")
public class VisitaController {

    private final VisitaService visitaService;

    public VisitaController(VisitaService visitaService) {
        this.visitaService = visitaService;
    }

    @GetMapping("/tecnicos")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public List<UsuarioResponse> listarTecnicos() {
        return visitaService.listarTecnicosAtivos();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public List<VisitaResponse> listarAgenda(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam(required = false) Long tecnicoId
    ) {
        return visitaService.listarAgenda(data, tecnicoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public VisitaResponse agendar(
            @Valid @RequestBody AgendarVisitaRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return visitaService.agendar(request, usuario.getId());
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
    public VisitaResponse cancelar(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return visitaService.cancelar(id, usuario.getId());
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('TECNICO')")
    public List<VisitaResponse> listarMinhas(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return visitaService.listarMinhasVisitas(usuario.getId());
    }

    @PatchMapping("/{id}/iniciar")
    @PreAuthorize("hasRole('TECNICO')")
    public VisitaResponse iniciar(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return visitaService.iniciar(id, usuario.getId());
    }

    @PatchMapping("/{id}/concluir")
    @PreAuthorize("hasRole('TECNICO')")
    public VisitaResponse concluir(
            @PathVariable Long id,
            @Valid @RequestBody ConcluirVisitaRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return visitaService.concluir(id, request, usuario.getId());
    }
}
