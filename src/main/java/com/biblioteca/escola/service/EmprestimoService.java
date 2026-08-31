package com.biblioteca.escola.service;

import com.biblioteca.escola.domain.Emprestimo;
import com.biblioteca.escola.domain.Leitor;
import com.biblioteca.escola.domain.Livro;
import com.biblioteca.escola.domain.StatusEmprestimo;
import com.biblioteca.escola.domain.Usuario;
import com.biblioteca.escola.dto.DevolucaoRequest;
import com.biblioteca.escola.dto.EmprestimoRequest;
import com.biblioteca.escola.dto.EmprestimoResponse;
import com.biblioteca.escola.dto.ProrrogacaoRequest;
import com.biblioteca.escola.exception.RecursoNaoEncontradoException;
import com.biblioteca.escola.exception.RegraNegocioException;
import com.biblioteca.escola.repository.EmprestimoRepository;
import com.biblioteca.escola.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmprestimoService {

    private final EmprestimoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final LivroService livroService;
    private final LeitorService leitorService;
    private final ConfiguracaoService configuracaoService;

    @Transactional(readOnly = true)
    public Page<EmprestimoResponse> listar(StatusEmprestimo status, Long leitorId, Pageable pageable) {
        Page<Emprestimo> pagina;
        if (status != null) {
            pagina = repository.findByStatus(status, pageable);
        } else if (leitorId != null) {
            pagina = repository.findByLeitorId(leitorId, pageable);
        } else {
            pagina = repository.findAll(pageable);
        }
        return pagina.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<EmprestimoResponse> atrasados() {
        return repository.findByDataDevolucaoRealIsNullAndDataPrevistaDevolucaoBefore(LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmprestimoResponse buscarResponse(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public EmprestimoResponse registrar(EmprestimoRequest req, Long usuarioIdOperador) {
        Livro livro = livroService.buscar(req.livroId());
        Leitor leitor = leitorService.buscar(req.leitorId());

        if (!leitor.isAtivo()) {
            throw new RegraNegocioException("O leitor \"" + leitor.getNome() + "\" esta inativo");
        }

        int maxEmprestimos = configuracaoService.getInt(ConfiguracaoChave.MAX_EMPRESTIMOS_POR_LEITOR, 3);
        long emAberto = repository.countByLeitorIdAndDataDevolucaoRealIsNull(leitor.getId());
        if (emAberto >= maxEmprestimos) {
            throw new RegraNegocioException(
                    "O leitor ja possui " + emAberto + " emprestimo(s) em aberto (limite: " + maxEmprestimos + ")");
        }

        boolean bloquearComAtraso = configuracaoService.getBoolean(ConfiguracaoChave.BLOQUEAR_LEITOR_COM_ATRASO, true);
        if (bloquearComAtraso && repository.existeAtrasoParaLeitor(leitor.getId(), LocalDate.now())) {
            throw new RegraNegocioException("O leitor possui devolucao em atraso e nao pode pegar novos livros");
        }

        LocalDate hoje = LocalDate.now();
        LocalDate dataPrevista = definirDataPrevista(req.dataPrevistaDevolucao(), hoje);

        livroService.baixarExemplar(livro);

        Emprestimo emprestimo = Emprestimo.builder()
                .livro(livro)
                .leitor(leitor)
                .registradoPor(referenciaUsuario(usuarioIdOperador))
                .dataEmprestimo(hoje)
                .dataPrevistaDevolucao(dataPrevista)
                .status(StatusEmprestimo.EMPRESTADO)
                .prorrogacoes(0)
                .observacao(req.observacao())
                .build();

        return toResponse(repository.save(emprestimo));
    }

    @Transactional
    public EmprestimoResponse devolver(Long id, DevolucaoRequest req, Long usuarioIdOperador) {
        Emprestimo emprestimo = buscarEntidade(id);
        if (!emprestimo.estaEmAberto()) {
            throw new RegraNegocioException("Este emprestimo ja foi devolvido em " + emprestimo.getDataDevolucaoReal());
        }

        LocalDate dataDevolucao = req != null && req.dataDevolucao() != null ? req.dataDevolucao() : LocalDate.now();
        if (dataDevolucao.isBefore(emprestimo.getDataEmprestimo())) {
            throw new RegraNegocioException("A data de devolucao nao pode ser anterior a data do emprestimo");
        }

        emprestimo.setDataDevolucaoReal(dataDevolucao);
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        if (req != null && req.observacao() != null && !req.observacao().isBlank()) {
            emprestimo.setObservacao(concatenar(emprestimo.getObservacao(), "Devolucao: " + req.observacao()));
        }

        livroService.devolverExemplar(emprestimo.getLivro());
        return toResponse(repository.save(emprestimo));
    }

    /**
     * Prorrogacao de prazo. So o ADMIN chega aqui (controle via @PreAuthorize no controller).
     */
    @Transactional
    public EmprestimoResponse prorrogar(Long id, ProrrogacaoRequest req) {
        Emprestimo emprestimo = buscarEntidade(id);
        if (!emprestimo.estaEmAberto()) {
            throw new RegraNegocioException("Nao da para prorrogar um emprestimo ja devolvido");
        }

        int maxProrrogacoes = configuracaoService.getInt(ConfiguracaoChave.MAX_PRORROGACOES, 2);
        if (emprestimo.getProrrogacoes() >= maxProrrogacoes) {
            throw new RegraNegocioException("Limite de prorrogacoes atingido (" + maxProrrogacoes + ")");
        }

        LocalDate prazoAtual = emprestimo.getDataPrevistaDevolucao();
        LocalDate novoPrazo = calcularNovoPrazo(req, prazoAtual);

        if (!novoPrazo.isAfter(prazoAtual)) {
            throw new RegraNegocioException("A nova data precisa ser posterior ao prazo atual (" + prazoAtual + ")");
        }

        int diasMax = configuracaoService.getInt(ConfiguracaoChave.DIAS_MAX_POR_PRORROGACAO, 7);
        long diasAdicionados = ChronoUnit.DAYS.between(prazoAtual, novoPrazo);
        if (diasAdicionados > diasMax) {
            throw new RegraNegocioException(
                    "Cada prorrogacao pode adicionar no maximo " + diasMax + " dias (tentou " + diasAdicionados + ")");
        }

        emprestimo.setDataPrevistaDevolucao(novoPrazo);
        emprestimo.setProrrogacoes(emprestimo.getProrrogacoes() + 1);
        if (emprestimo.getStatus() == StatusEmprestimo.ATRASADO && !novoPrazo.isBefore(LocalDate.now())) {
            emprestimo.setStatus(StatusEmprestimo.EMPRESTADO);
        }
        if (req.motivo() != null && !req.motivo().isBlank()) {
            emprestimo.setObservacao(concatenar(emprestimo.getObservacao(), "Prorrogacao: " + req.motivo()));
        }

        return toResponse(repository.save(emprestimo));
    }

    /** Marca como ATRASADO os emprestimos vencidos. Chamado pelo scheduler. */
    @Transactional
    public int atualizarAtrasados() {
        List<Emprestimo> vencidos = repository
                .findByDataDevolucaoRealIsNullAndDataPrevistaDevolucaoBefore(LocalDate.now());
        int alterados = 0;
        for (Emprestimo e : vencidos) {
            if (e.getStatus() != StatusEmprestimo.ATRASADO) {
                e.setStatus(StatusEmprestimo.ATRASADO);
                alterados++;
            }
        }
        return alterados;
    }

    @Transactional(readOnly = true)
    public Emprestimo buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> RecursoNaoEncontradoException.de("Emprestimo", id));
    }

    // ---------- helpers ----------

    private EmprestimoResponse toResponse(Emprestimo e) {
        return EmprestimoResponse.de(e, diasEmAtraso(e));
    }

    private long diasEmAtraso(Emprestimo e) {
        LocalDate fim = e.getDataDevolucaoReal() != null ? e.getDataDevolucaoReal() : LocalDate.now();
        if (fim.isAfter(e.getDataPrevistaDevolucao())) {
            return ChronoUnit.DAYS.between(e.getDataPrevistaDevolucao(), fim);
        }
        return 0;
    }

    private LocalDate definirDataPrevista(LocalDate informada, LocalDate hoje) {
        if (informada != null) {
            if (!informada.isAfter(hoje)) {
                throw new RegraNegocioException("A data prevista de devolucao deve ser futura");
            }
            return informada;
        }
        int dias = configuracaoService.getInt(ConfiguracaoChave.DIAS_PRAZO_DEVOLUCAO, 14);
        return hoje.plusDays(dias);
    }

    private LocalDate calcularNovoPrazo(ProrrogacaoRequest req, LocalDate prazoAtual) {
        if (req.novaData() != null) {
            return req.novaData();
        }
        if (req.diasAdicionais() != null) {
            return prazoAtual.plusDays(req.diasAdicionais());
        }
        throw new RegraNegocioException("Informe 'diasAdicionais' ou 'novaData' para prorrogar");
    }

    private Usuario referenciaUsuario(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        return usuarioRepository.findById(usuarioId).orElse(null);
    }

    private String concatenar(String atual, String novo) {
        if (atual == null || atual.isBlank()) {
            return novo;
        }
        return atual + " | " + novo;
    }
}
