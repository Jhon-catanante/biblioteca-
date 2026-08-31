package com.biblioteca.escola.exception;

/**
 * Erro de regra de negocio (ex.: leitor com atraso, sem exemplar disponivel).
 * Vira HTTP 422.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
