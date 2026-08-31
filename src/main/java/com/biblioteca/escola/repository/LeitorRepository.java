package com.biblioteca.escola.repository;

import com.biblioteca.escola.domain.Leitor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeitorRepository extends JpaRepository<Leitor, Long> {

    boolean existsByMatricula(String matricula);

    Page<Leitor> findByNomeContainingIgnoreCaseOrMatriculaContainingIgnoreCase(
            String nome, String matricula, Pageable pageable);
}
