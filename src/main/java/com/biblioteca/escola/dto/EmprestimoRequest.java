package com.biblioteca.escola.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Registro de um novo emprestimo. Se dataPrevistaDevolucao vier null,
 * o sistema calcula usando a regra DIAS_PRAZO_DEVOLUCAO.
 */
public record EmprestimoRequest(
        @NotNull Long livroId,
        @NotNull Long leitorId,
        java.time.LocalDate dataPrevistaDevolucao,
        String observacao) {
}
