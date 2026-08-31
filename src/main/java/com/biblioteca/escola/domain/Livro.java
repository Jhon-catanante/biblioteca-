package com.biblioteca.escola.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "livro")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String autor;

    @Column(unique = true)
    private String isbn;

    private Integer anoPublicacao;

    /** Quantidade total de exemplares no acervo. */
    @Column(nullable = false)
    private Integer quantidadeTotal;

    /** Quantidade disponivel para emprestimo (total - emprestados). */
    @Column(nullable = false)
    private Integer quantidadeDisponivel;

    /** Controle de concorrencia otimista para nao emprestar o mesmo exemplar duas vezes. */
    @Version
    private Long versao;

    public boolean temExemplarDisponivel() {
        return quantidadeDisponivel != null && quantidadeDisponivel > 0;
    }
}
