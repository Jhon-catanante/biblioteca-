package com.biblioteca.escola.service;

import com.biblioteca.escola.domain.Configuracao;
import com.biblioteca.escola.exception.RecursoNaoEncontradoException;
import com.biblioteca.escola.exception.RegraNegocioException;
import com.biblioteca.escola.repository.ConfiguracaoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConfiguracaoService {

    private final ConfiguracaoRepository repository;

    @Transactional(readOnly = true)
    public List<Configuracao> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Configuracao buscar(String chave) {
        return repository.findById(chave)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Configuracao '" + chave + "' nao existe"));
    }

    @Transactional
    public Configuracao atualizar(String chave, String novoValor) {
        Configuracao config = buscar(chave);
        validar(chave, novoValor);
        config.setValor(novoValor.trim());
        return repository.save(config);
    }

    @Transactional(readOnly = true)
    public int getInt(String chave, int padrao) {
        return repository.findById(chave)
                .map(c -> parseIntSeguro(c.getValor(), padrao))
                .orElse(padrao);
    }

    @Transactional(readOnly = true)
    public boolean getBoolean(String chave, boolean padrao) {
        return repository.findById(chave)
                .map(c -> Boolean.parseBoolean(c.getValor().trim()))
                .orElse(padrao);
    }

    private void validar(String chave, String valor) {
        switch (chave) {
            case ConfiguracaoChave.DIAS_PRAZO_DEVOLUCAO,
                 ConfiguracaoChave.MAX_EMPRESTIMOS_POR_LEITOR,
                 ConfiguracaoChave.MAX_PRORROGACOES,
                 ConfiguracaoChave.DIAS_MAX_POR_PRORROGACAO -> {
                int n = parseIntSeguro(valor, Integer.MIN_VALUE);
                if (n < 0) {
                    throw new RegraNegocioException("A configuracao '" + chave + "' deve ser um numero inteiro >= 0");
                }
            }
            case ConfiguracaoChave.BLOQUEAR_LEITOR_COM_ATRASO -> {
                String v = valor.trim().toLowerCase();
                if (!v.equals("true") && !v.equals("false")) {
                    throw new RegraNegocioException("A configuracao '" + chave + "' deve ser 'true' ou 'false'");
                }
            }
            default -> {
                // chave livre, sem validacao especifica
            }
        }
    }

    private int parseIntSeguro(String valor, int padrao) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            return padrao;
        }
    }
}
