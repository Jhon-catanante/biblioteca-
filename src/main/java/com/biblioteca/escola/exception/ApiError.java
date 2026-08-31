package com.biblioteca.escola.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<String> detalhes) {

    public static ApiError of(int status, String erro, String mensagem, String caminho, List<String> detalhes) {
        return new ApiError(LocalDateTime.now(), status, erro, mensagem, caminho,
                detalhes == null ? List.of() : detalhes);
    }
}
