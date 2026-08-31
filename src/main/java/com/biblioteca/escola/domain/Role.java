package com.biblioteca.escola.domain;

/**
 * Papeis de acesso do sistema.
 * ADMIN      -> pode mexer na regra de negocio, prorrogar prazos, gerenciar usuarios.
 * FUNCIONARIO -> operacao do dia a dia (cadastrar livro/leitor, emprestar, devolver).
 */
public enum Role {
    ADMIN,
    FUNCIONARIO
}
