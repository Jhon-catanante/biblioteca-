package com.biblioteca.escola.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "emprestimo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id")
    private Livro livro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "leitor_id")
    private Leitor leitor;

    /** Usuario (funcionario/admin) que registrou o emprestimo. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;

    @Column(nullable = false)
    private LocalDate dataEmprestimo;

    /** Ate quando o leitor tem que devolver. Pode ser aumentada pelo admin. */
    @Column(nullable = false)
    private LocalDate dataPrevistaDevolucao;

    /** Preenchida quando o livro volta. Null = ainda emprestado. */
    private LocalDate dataDevolucaoReal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusEmprestimo status;

    /** Quantas vezes o prazo ja foi prorrogado. */
    @Builder.Default
    @Column(nullable = false)
    private Integer prorrogacoes = 0;

    private String observacao;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @jakarta.persistence.PrePersist
    void prePersist() {
        this.criadoEm = LocalDateTime.now();
        if (this.prorrogacoes == null) {
            this.prorrogacoes = 0;
        }
        if (this.status == null) {
            this.status = StatusEmprestimo.EMPRESTADO;
        }
    }

    public boolean estaEmAberto() {
        return dataDevolucaoReal == null;
    }

    public boolean estaAtrasado(LocalDate referencia) {
        return estaEmAberto() && dataPrevistaDevolucao.isBefore(referencia);
    }
}
