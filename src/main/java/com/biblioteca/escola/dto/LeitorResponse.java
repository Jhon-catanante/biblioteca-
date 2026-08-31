package com.biblioteca.escola.dto;

import com.biblioteca.escola.domain.Leitor;

public record LeitorResponse(
        Long id,
        String nome,
        String matricula,
        String email,
        String telefone,
        String turma,
        boolean ativo) {

    public static LeitorResponse de(Leitor l) {
        return new LeitorResponse(l.getId(), l.getNome(), l.getMatricula(), l.getEmail(),
                l.getTelefone(), l.getTurma(), l.isAtivo());
    }
}
