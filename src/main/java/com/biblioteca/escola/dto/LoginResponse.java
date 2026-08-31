package com.biblioteca.escola.dto;

public record LoginResponse(
        String token,
        String tipo,
        Long usuarioId,
        String nome,
        String email,
        String role) {

    public static LoginResponse bearer(String token, Long usuarioId, String nome, String email, String role) {
        return new LoginResponse(token, "Bearer", usuarioId, nome, email, role);
    }
}
