package com.biblioteca.escola.service;

import com.biblioteca.escola.domain.Usuario;
import com.biblioteca.escola.dto.UsuarioRequest;
import com.biblioteca.escola.dto.UsuarioUpdateRequest;
import com.biblioteca.escola.exception.RecursoNaoEncontradoException;
import com.biblioteca.escola.exception.RegraNegocioException;
import com.biblioteca.escola.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Usuario", id));
    }

    @Transactional
    public Usuario criar(UsuarioRequest req) {
        if (repository.existsByEmail(req.email())) {
            throw new RegraNegocioException("Ja existe um usuario com o email " + req.email());
        }
        Usuario usuario = Usuario.builder()
                .nome(req.nome())
                .email(req.email())
                .senha(passwordEncoder.encode(req.senha()))
                .role(req.role())
                .ativo(true)
                .build();
        return repository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Long id, UsuarioUpdateRequest req) {
        Usuario usuario = buscar(id);
        if (!usuario.getEmail().equals(req.email()) && repository.existsByEmail(req.email())) {
            throw new RegraNegocioException("Ja existe um usuario com o email " + req.email());
        }
        usuario.setNome(req.nome());
        usuario.setEmail(req.email());
        usuario.setRole(req.role());
        return repository.save(usuario);
    }

    @Transactional
    public void alterarSenha(Long id, String novaSenha) {
        Usuario usuario = buscar(id);
        usuario.setSenha(passwordEncoder.encode(novaSenha));
        repository.save(usuario);
    }

    @Transactional
    public void definirAtivo(Long id, boolean ativo) {
        Usuario usuario = buscar(id);
        usuario.setAtivo(ativo);
        repository.save(usuario);
    }

    @Transactional
    public void remover(Long id) {
        Usuario usuario = buscar(id);
        repository.delete(usuario);
    }
}
