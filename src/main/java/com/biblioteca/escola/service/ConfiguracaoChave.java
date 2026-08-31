package com.biblioteca.escola.service;

import java.util.List;

/**
 * Catalogo das regras de negocio parametrizaveis e seus valores padrao.
 * O admin pode alterar o "valor" em runtime pelo endpoint /api/configuracoes.
 */
public final class ConfiguracaoChave {

    private ConfiguracaoChave() {
    }

    public static final String DIAS_PRAZO_DEVOLUCAO = "DIAS_PRAZO_DEVOLUCAO";
    public static final String MAX_EMPRESTIMOS_POR_LEITOR = "MAX_EMPRESTIMOS_POR_LEITOR";
    public static final String MAX_PRORROGACOES = "MAX_PRORROGACOES";
    public static final String DIAS_MAX_POR_PRORROGACAO = "DIAS_MAX_POR_PRORROGACAO";
    public static final String BLOQUEAR_LEITOR_COM_ATRASO = "BLOQUEAR_LEITOR_COM_ATRASO";

    public record Padrao(String chave, String valor, String descricao) {
    }

    public static List<Padrao> padroes() {
        return List.of(
                new Padrao(DIAS_PRAZO_DEVOLUCAO, "14",
                        "Prazo padrao (em dias) para devolucao ao registrar um emprestimo"),
                new Padrao(MAX_EMPRESTIMOS_POR_LEITOR, "3",
                        "Quantidade maxima de emprestimos em aberto por leitor"),
                new Padrao(MAX_PRORROGACOES, "2",
                        "Quantas vezes o prazo de um emprestimo pode ser prorrogado"),
                new Padrao(DIAS_MAX_POR_PRORROGACAO, "7",
                        "Numero maximo de dias adicionados por prorrogacao"),
                new Padrao(BLOQUEAR_LEITOR_COM_ATRASO, "true",
                        "Se true, impede novo emprestimo para leitor com devolucao atrasada"));
    }
}
