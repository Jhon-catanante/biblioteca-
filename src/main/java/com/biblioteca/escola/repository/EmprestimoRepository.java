package com.biblioteca.escola.repository;

import com.biblioteca.escola.domain.Emprestimo;
import com.biblioteca.escola.domain.StatusEmprestimo;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    Page<Emprestimo> findByStatus(StatusEmprestimo status, Pageable pageable);

    Page<Emprestimo> findByLeitorId(Long leitorId, Pageable pageable);

    long countByLeitorIdAndDataDevolucaoRealIsNull(Long leitorId);

    List<Emprestimo> findByDataDevolucaoRealIsNullAndDataPrevistaDevolucaoBefore(LocalDate referencia);

    @Query("select count(e) > 0 from Emprestimo e "
            + "where e.leitor.id = :leitorId "
            + "and e.dataDevolucaoReal is null "
            + "and e.dataPrevistaDevolucao < :hoje")
    boolean existeAtrasoParaLeitor(@Param("leitorId") Long leitorId, @Param("hoje") LocalDate hoje);
}
