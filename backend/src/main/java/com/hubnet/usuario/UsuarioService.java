package com.hubnet.usuario;

import com.hubnet.common.RecursoNaoEncontradoException;
import com.hubnet.common.RegraNegocioException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    @Transactional
    public UsuarioResponse criar(CriarUsuarioRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este e-mail.");
        }

        Usuario novoUsuario = new Usuario(
                request.nome().trim(),
                emailNormalizado,
                passwordEncoder.encode(request.senha()),
                request.perfil()
        );
        return UsuarioResponse.from(usuarioRepository.save(novoUsuario));
    }

    @Transactional
    public UsuarioResponse atualizarStatus(Long id, boolean ativo, Long usuarioLogadoId) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        if (!ativo && usuario.getId().equals(usuarioLogadoId)) {
            throw new RegraNegocioException("Você não pode desativar o seu próprio usuário.");
        }

        usuario.setAtivo(ativo);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }
}
