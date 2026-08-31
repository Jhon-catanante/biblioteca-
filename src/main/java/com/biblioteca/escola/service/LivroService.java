package com.biblioteca.escola.service;

import com.biblioteca.escola.domain.Livro;
import com.biblioteca.escola.dto.LivroRequest;
import com.biblioteca.escola.exception.RecursoNaoEncontradoException;
import com.biblioteca.escola.exception.RegraNegocioException;
import com.biblioteca.escola.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class LivroService {

    private final LivroRepository repository;

    @Transactional(readOnly = true)
    public Page<Livro> listar(String busca, Pageable pageable) {
        if (StringUtils.hasText(busca)) {
            return repository.findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(busca, busca, pageable);
        }
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Livro buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Livro", id));
    }

    @Transactional
    public Livro criar(LivroRequest req) {
        if (StringUtils.hasText(req.isbn()) && repository.existsByIsbn(req.isbn())) {
            throw new RegraNegocioException("Ja existe um livro com o ISBN " + req.isbn());
        }
        Livro livro = Livro.builder()
                .titulo(req.titulo())
                .autor(req.autor())
                .isbn(StringUtils.hasText(req.isbn()) ? req.isbn() : null)
                .anoPublicacao(req.anoPublicacao())
                .quantidadeTotal(req.quantidadeTotal())
                .quantidadeDisponivel(req.quantidadeTotal())
                .build();
        return repository.save(livro);
    }

    @Transactional
    public Livro atualizar(Long id, LivroRequest req) {
        Livro livro = buscar(id);

        int emprestados = livro.getQuantidadeTotal() - livro.getQuantidadeDisponivel();
        if (req.quantidadeTotal() < emprestados) {
            throw new RegraNegocioException(
                    "Quantidade total (" + req.quantidadeTotal() + ") menor que os "
                            + emprestados + " exemplares atualmente emprestados");
        }

        if (StringUtils.hasText(req.isbn())
                && !req.isbn().equals(livro.getIsbn())
                && repository.existsByIsbn(req.isbn())) {
            throw new RegraNegocioException("Ja existe um livro com o ISBN " + req.isbn());
        }

        livro.setTitulo(req.titulo());
        livro.setAutor(req.autor());
        livro.setIsbn(StringUtils.hasText(req.isbn()) ? req.isbn() : null);
        livro.setAnoPublicacao(req.anoPublicacao());
        livro.setQuantidadeTotal(req.quantidadeTotal());
        livro.setQuantidadeDisponivel(req.quantidadeTotal() - emprestados);
        return repository.save(livro);
    }

    @Transactional
    public void remover(Long id) {
        Livro livro = buscar(id);
        if (livro.getQuantidadeDisponivel() < livro.getQuantidadeTotal()) {
            throw new RegraNegocioException("Nao e possivel remover: ha exemplares emprestados deste livro");
        }
        repository.delete(livro);
    }

    /** Usado pelo EmprestimoService. */
    @Transactional
    public void baixarExemplar(Livro livro) {
        if (!livro.temExemplarDisponivel()) {
            throw new RegraNegocioException("Nao ha exemplares disponiveis do livro \"" + livro.getTitulo() + "\"");
        }
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);
        repository.save(livro);
    }

    @Transactional
    public void devolverExemplar(Livro livro) {
        if (livro.getQuantidadeDisponivel() < livro.getQuantidadeTotal()) {
            livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + 1);
            repository.save(livro);
        }
    }
}
