package com.biblioteca.escola.controller;

import com.biblioteca.escola.domain.StatusEmprestimo;
import com.biblioteca.escola.dto.DevolucaoRequest;
import com.biblioteca.escola.dto.EmprestimoRequest;
import com.biblioteca.escola.dto.EmprestimoResponse;
import com.biblioteca.escola.dto.ProrrogacaoRequest;
import com.biblioteca.escola.security.UsuarioDetails;
import com.biblioteca.escola.service.EmprestimoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/emprestimos")
@RequiredArgsConstructor
public class EmprestimoController {

    private final EmprestimoService service;

    @GetMapping
    public Page<EmprestimoResponse> listar(
            @RequestParam(required = false) StatusEmprestimo status,
            @RequestParam(required = false) Long leitorId,
            @PageableDefault(size = 20, sort = "dataEmprestimo") Pageable pageable) {
        return service.listar(status, leitorId, pageable);
    }

    @GetMapping("/atrasados")
    public List<EmprestimoResponse> atrasados() {
        return service.atrasados();
    }

    @GetMapping("/{id}")
    public EmprestimoResponse buscar(@PathVariable Long id) {
        return service.buscarResponse(id);
    }

    /** Registrar emprestimo: ADMIN ou FUNCIONARIO. */
    @PostMapping
    public ResponseEntity<EmprestimoResponse> registrar(
            @Valid @RequestBody EmprestimoRequest req,
            @AuthenticationPrincipal UsuarioDetails operador) {
        return ResponseEntity.status(201).body(service.registrar(req, operador.getId()));
    }

    /** Registrar devolucao: ADMIN ou FUNCIONARIO. */
    @PostMapping("/{id}/devolucao")
    public EmprestimoResponse devolver(
            @PathVariable Long id,
            @RequestBody(required = false) DevolucaoRequest req,
            @AuthenticationPrincipal UsuarioDetails operador) {
        return service.devolver(id, req, operador.getId());
    }

    /** Prorrogar prazo (aumentar o prazo de devolucao): somente ADMIN. */
    @PostMapping("/{id}/prorrogacao")
    @PreAuthorize("hasRole('ADMIN')")
    public EmprestimoResponse prorrogar(
            @PathVariable Long id,
            @Valid @RequestBody ProrrogacaoRequest req) {
        return service.prorrogar(id, req);
    }
}
