package com.biblioteca.escola.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Parametro de regra de negocio editavel pelo admin (chave/valor).
 * Ex.: DIAS_PRAZO_DEVOLUCAO = "14".
 */
@Entity
@Table(name = "configuracao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Configuracao {

    @Id
    @Column(length = 60)
    private String chave;

    @Column(nullable = false)
    private String valor;

    private String descricao;
}
