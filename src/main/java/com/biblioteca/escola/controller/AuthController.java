package com.biblioteca.escola.controller;

import com.biblioteca.escola.dto.LoginRequest;
import com.biblioteca.escola.dto.LoginResponse;
import com.biblioteca.escola.dto.UsuarioRequest;
import com.biblioteca.escola.dto.UsuarioResponse;
import com.biblioteca.escola.service.AuthService;
import com.biblioteca.escola.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    /** Publico: troca email+senha por um token JWT. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** Somente ADMIN pode cadastrar novos usuarios (funcionarios ou outros admins). */
    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponse> register(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse criado = UsuarioResponse.de(usuarioService.criar(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }
}
