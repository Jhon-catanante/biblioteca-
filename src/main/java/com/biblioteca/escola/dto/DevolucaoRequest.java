package com.biblioteca.escola.dto;

/** Data opcional da devolucao; se null usa a data de hoje. */
public record DevolucaoRequest(
        java.time.LocalDate dataDevolucao,
        String observacao) {
}
