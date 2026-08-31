package com.biblioteca.escola.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record LivroRequest(
        @NotBlank String titulo,
        @NotBlank String autor,
        String isbn,
        Integer anoPublicacao,
        @NotNull @PositiveOrZero Integer quantidadeTotal) {
}
