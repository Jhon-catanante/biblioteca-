package com.biblioteca.escola.dto;

import jakarta.validation.constraints.Positive;

/**
 * Prorrogacao de prazo (apenas ADMIN). Informe UM dos dois:
 * - diasAdicionais: soma N dias a data prevista atual; ou
 * - novaData: define a nova data prevista diretamente.
 */
public record ProrrogacaoRequest(
        @Positive Integer diasAdicionais,
        java.time.LocalDate novaData,
        String motivo) {
}
