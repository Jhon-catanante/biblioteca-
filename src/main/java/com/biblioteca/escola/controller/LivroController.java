package com.biblioteca.escola.controller;

import com.biblioteca.escola.dto.LivroRequest;
import com.biblioteca.escola.dto.LivroResponse;
import com.biblioteca.escola.service.LivroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/livros")
@RequiredArgsConstructor
public class LivroController {

    private final LivroService service;

    /** Leitura liberada para qualquer usuario autenticado (ADMIN ou FUNCIONARIO). */
    @GetMapping
    public Page<LivroResponse> listar(
            @RequestParam(required = false) String busca,
            @PageableDefault(size = 20, sort = "titulo") Pageable pageable) {
        return service.listar(busca, pageable).map(LivroResponse::de);
    }

    @GetMapping("/{id}")
    public LivroResponse buscar(@PathVariable Long id) {
        return LivroResponse.de(service.buscar(id));
    }

    @PostMapping
    public ResponseEntity<LivroResponse> criar(@Valid @RequestBody LivroRequest req) {
        return ResponseEntity.status(201).body(LivroResponse.de(service.criar(req)));
    }

    @PutMapping("/{id}")
    public LivroResponse atualizar(@PathVariable Long id, @Valid @RequestBody LivroRequest req) {
        return LivroResponse.de(service.atualizar(id, req));
    }

    /** Remover livro do acervo: somente ADMIN. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
