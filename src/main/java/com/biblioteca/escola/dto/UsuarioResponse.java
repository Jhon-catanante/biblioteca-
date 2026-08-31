package com.biblioteca.escola.dto;

import com.biblioteca.escola.domain.Usuario;
import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String role,
        boolean ativo,
        LocalDateTime criadoEm) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(),
                u.getRole().name(), u.isAtivo(), u.getCriadoEm());
    }
}
