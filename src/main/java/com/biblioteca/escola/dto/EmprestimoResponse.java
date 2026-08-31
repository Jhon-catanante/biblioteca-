package com.biblioteca.escola.dto;

import com.biblioteca.escola.domain.Emprestimo;
import java.time.LocalDate;

public record EmprestimoResponse(
        Long id,
        Long livroId,
        String livroTitulo,
        Long leitorId,
        String leitorNome,
        String leitorMatricula,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucaoReal,
        String status,
        Integer prorrogacoes,
        Long diasEmAtraso,
        String registradoPor,
        String observacao) {

    public static EmprestimoResponse de(Emprestimo e, long diasEmAtraso) {
        return new EmprestimoResponse(
                e.getId(),
                e.getLivro().getId(),
                e.getLivro().getTitulo(),
                e.getLeitor().getId(),
                e.getLeitor().getNome(),
                e.getLeitor().getMatricula(),
                e.getDataEmprestimo(),
                e.getDataPrevistaDevolucao(),
                e.getDataDevolucaoReal(),
                e.getStatus().name(),
                e.getProrrogacoes(),
                diasEmAtraso,
                e.getRegistradoPor() != null ? e.getRegistradoPor().getNome() : null,
                e.getObservacao());
    }
}
