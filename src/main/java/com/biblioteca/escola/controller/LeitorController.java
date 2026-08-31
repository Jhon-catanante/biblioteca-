package com.biblioteca.escola.controller;

import com.biblioteca.escola.dto.LeitorRequest;
import com.biblioteca.escola.dto.LeitorResponse;
import com.biblioteca.escola.service.LeitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leitores")
@RequiredArgsConstructor
public class LeitorController {

    private final LeitorService service;

    @GetMapping
    public Page<LeitorResponse> listar(
            @RequestParam(required = false) String busca,
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return service.listar(busca, pageable).map(LeitorResponse::de);
    }

    @GetMapping("/{id}")
    public LeitorResponse buscar(@PathVariable Long id) {
        return LeitorResponse.de(service.buscar(id));
    }

    @PostMapping
    public ResponseEntity<LeitorResponse> criar(@Valid @RequestBody LeitorRequest req) {
        return ResponseEntity.status(201).body(LeitorResponse.de(service.criar(req)));
    }

    @PutMapping("/{id}")
    public LeitorResponse atualizar(@PathVariable Long id, @Valid @RequestBody LeitorRequest req) {
        return LeitorResponse.de(service.atualizar(id, req));
    }

    @PatchMapping("/{id}/ativo")
    public ResponseEntity<Void> definirAtivo(@PathVariable Long id, @RequestParam boolean valor) {
        service.definirAtivo(id, valor);
        return ResponseEntity.noContent().build();
    }

    /** Remover leitor: somente ADMIN. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
