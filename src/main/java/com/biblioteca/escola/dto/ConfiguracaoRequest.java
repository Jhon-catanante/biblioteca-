package com.biblioteca.escola.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfiguracaoRequest(
        @NotBlank String valor) {
}
