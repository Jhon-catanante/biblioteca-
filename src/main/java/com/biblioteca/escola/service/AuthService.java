package com.biblioteca.escola.service;

import com.biblioteca.escola.dto.LoginRequest;
import com.biblioteca.escola.dto.LoginResponse;
import com.biblioteca.escola.security.JwtService;
import com.biblioteca.escola.security.UsuarioDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha()));

        UsuarioDetails details = (UsuarioDetails) auth.getPrincipal();
        String token = jwtService.gerarToken(details);

        return LoginResponse.bearer(
                token,
                details.getId(),
                details.getNome(),
                details.getUsername(),
                details.getUsuario().getRole().name());
    }
}
