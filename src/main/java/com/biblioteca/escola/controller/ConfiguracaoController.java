package com.biblioteca.escola.controller;

import com.biblioteca.escola.dto.ConfiguracaoRequest;
import com.biblioteca.escola.dto.ConfiguracaoResponse;
import com.biblioteca.escola.service.ConfiguracaoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Regras de negocio parametrizaveis. Leitura para autenticados; alteracao so ADMIN.
 */
@RestController
@RequestMapping("/api/configuracoes")
@RequiredArgsConstructor
public class ConfiguracaoController {

    private final ConfiguracaoService service;

    @GetMapping
    public List<ConfiguracaoResponse> listar() {
        return service.listar().stream().map(ConfiguracaoResponse::de).toList();
    }

    @GetMapping("/{chave}")
    public ConfiguracaoResponse buscar(@PathVariable String chave) {
        return ConfiguracaoResponse.de(service.buscar(chave));
    }

    @PutMapping("/{chave}")
    @PreAuthorize("hasRole('ADMIN')")
    public ConfiguracaoResponse atualizar(@PathVariable String chave, @Valid @RequestBody ConfiguracaoRequest req) {
        return ConfiguracaoResponse.de(service.atualizar(chave, req.valor()));
    }
}
