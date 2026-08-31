package com.biblioteca.escola.service;

import com.biblioteca.escola.domain.Leitor;
import com.biblioteca.escola.dto.LeitorRequest;
import com.biblioteca.escola.exception.RecursoNaoEncontradoException;
import com.biblioteca.escola.exception.RegraNegocioException;
import com.biblioteca.escola.repository.LeitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class LeitorService {

    private final LeitorRepository repository;

    @Transactional(readOnly = true)
    public Page<Leitor> listar(String busca, Pageable pageable) {
        if (StringUtils.hasText(busca)) {
            return repository.findByNomeContainingIgnoreCaseOrMatriculaContainingIgnoreCase(busca, busca, pageable);
        }
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Leitor buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Leitor", id));
    }

    @Transactional
    public Leitor criar(LeitorRequest req) {
        if (repository.existsByMatricula(req.matricula())) {
            throw new RegraNegocioException("Ja existe um leitor com a matricula " + req.matricula());
        }
        Leitor leitor = Leitor.builder()
                .nome(req.nome())
                .matricula(req.matricula())
                .email(req.email())
                .telefone(req.telefone())
                .turma(req.turma())
                .ativo(true)
                .build();
        return repository.save(leitor);
    }

    @Transactional
    public Leitor atualizar(Long id, LeitorRequest req) {
        Leitor leitor = buscar(id);
        if (!leitor.getMatricula().equals(req.matricula()) && repository.existsByMatricula(req.matricula())) {
            throw new RegraNegocioException("Ja existe um leitor com a matricula " + req.matricula());
        }
        leitor.setNome(req.nome());
        leitor.setMatricula(req.matricula());
        leitor.setEmail(req.email());
        leitor.setTelefone(req.telefone());
        leitor.setTurma(req.turma());
        return repository.save(leitor);
    }

    @Transactional
    public void definirAtivo(Long id, boolean ativo) {
        Leitor leitor = buscar(id);
        leitor.setAtivo(ativo);
        repository.save(leitor);
    }

    @Transactional
    public void remover(Long id) {
        repository.delete(buscar(id));
    }
}
