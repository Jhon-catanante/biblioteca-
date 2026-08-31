package com.biblioteca.escola.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Pessoa que pega livros emprestados (aluno, professor, etc.).
 */
@Entity
@Table(name = "leitor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Leitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    /** Matricula do aluno / identificador interno. */
    @Column(nullable = false, unique = true)
    private String matricula;

    private String email;

    private String telefone;

    /** Turma / serie / departamento. */
    private String turma;

    @Builder.Default
    @Column(nullable = false)
    private boolean ativo = true;
}
