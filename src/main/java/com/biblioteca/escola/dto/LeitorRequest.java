package com.biblioteca.escola.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LeitorRequest(
        @NotBlank String nome,
        @NotBlank String matricula,
        @Email String email,
        String telefone,
        String turma) {
}
