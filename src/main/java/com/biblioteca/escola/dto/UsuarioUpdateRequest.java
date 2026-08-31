package com.biblioteca.escola.dto;

import com.biblioteca.escola.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Atualizacao de usuario sem trocar a senha (use PATCH /usuarios/{id}/senha para isso). */
public record UsuarioUpdateRequest(
        @NotBlank String nome,
        @NotBlank @Email String email,
        @NotNull Role role) {
}
