package com.biblioteca.escola.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AtualizarSenhaRequest(
        @NotBlank @Size(min = 6, max = 100) String novaSenha) {
}
