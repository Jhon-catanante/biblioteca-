package com.biblioteca.escola.config;

import com.biblioteca.escola.domain.Configuracao;
import com.biblioteca.escola.domain.Role;
import com.biblioteca.escola.domain.Usuario;
import com.biblioteca.escola.repository.ConfiguracaoRepository;
import com.biblioteca.escola.repository.UsuarioRepository;
import com.biblioteca.escola.service.ConfiguracaoChave;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cria o admin inicial e semeia as regras de negocio padrao na primeira execucao.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ConfiguracaoRepository configuracaoRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin-inicial.nome}")
    private String adminNome;

    @Value("${app.admin-inicial.email}")
    private String adminEmail;

    @Value("${app.admin-inicial.senha}")
    private String adminSenha;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedConfiguracoes();
    }

    private void seedAdmin() {
        if (usuarioRepository.existsByEmail(adminEmail)) {
            return;
        }
        Usuario admin = Usuario.builder()
                .nome(adminNome)
                .email(adminEmail)
                .senha(passwordEncoder.encode(adminSenha))
                .role(Role.ADMIN)
                .ativo(true)
                .build();
        usuarioRepository.save(admin);
        log.info("Admin inicial criado: {} / senha: {}", adminEmail, adminSenha);
    }

    private void seedConfiguracoes() {
        for (ConfiguracaoChave.Padrao padrao : ConfiguracaoChave.padroes()) {
            if (!configuracaoRepository.existsById(padrao.chave())) {
                configuracaoRepository.save(Configuracao.builder()
                        .chave(padrao.chave())
                        .valor(padrao.valor())
                        .descricao(padrao.descricao())
                        .build());
            }
        }
    }
}
