package com.biblioteca.escola.dto;

import com.biblioteca.escola.domain.Livro;

public record LivroResponse(
        Long id,
        String titulo,
        String autor,
        String isbn,
        Integer anoPublicacao,
        Integer quantidadeTotal,
        Integer quantidadeDisponivel) {

    public static LivroResponse de(Livro l) {
        return new LivroResponse(l.getId(), l.getTitulo(), l.getAutor(), l.getIsbn(),
                l.getAnoPublicacao(), l.getQuantidadeTotal(), l.getQuantidadeDisponivel());
    }
}
