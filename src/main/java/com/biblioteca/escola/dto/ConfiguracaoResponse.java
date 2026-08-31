package com.biblioteca.escola.dto;

import com.biblioteca.escola.domain.Configuracao;

public record ConfiguracaoResponse(
        String chave,
        String valor,
        String descricao) {

    public static ConfiguracaoResponse de(Configuracao c) {
        return new ConfiguracaoResponse(c.getChave(), c.getValor(), c.getDescricao());
    }
}
