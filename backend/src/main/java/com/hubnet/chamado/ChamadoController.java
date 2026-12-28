package com.hubnet.chamado;

import com.hubnet.auth.UsuarioAutenticado;
import jakarta.validation.Valid;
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

import java.util.List;

@RestController
@RequestMapping("/api/chamados")
@PreAuthorize("hasAnyRole('ADMIN', 'ATENDENTE')")
public class ChamadoController {

    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @GetMapping
    public List<ChamadoResumoResponse> listar(
            @RequestParam(required = false) SituacaoChamado situacao,
            @RequestParam(required = false) PrioridadeChamado prioridade,
            @RequestParam(required = false) String bairro,
            @RequestParam(required = false) Boolean somenteAtrasados
    ) {
        return chamadoService.listar(situacao, prioridade, bairro, somenteAtrasados);
    }

    @GetMapping("/{id}")
    public ChamadoDetalheResponse buscarDetalhe(@PathVariable Long id) {
        return chamadoService.buscarDetalhe(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChamadoResumoResponse criar(
            @Valid @RequestBody CriarChamadoRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return chamadoService.criar(request, usuario.getId());
    }

    @PatchMapping("/{id}")
    public ChamadoResumoResponse atualizar(
            @PathVariable Long id,
            @RequestBody AtualizarChamadoRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return chamadoService.atualizar(id, request, usuario.getId());
    }

    @PostMapping("/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioResponse comentar(
            @PathVariable Long id,
            @Valid @RequestBody CriarComentarioRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return chamadoService.adicionarComentario(id, request, usuario.getId());
    }
}
