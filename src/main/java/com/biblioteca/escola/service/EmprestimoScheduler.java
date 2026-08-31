package com.biblioteca.escola.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Roda todo dia 00:05 e marca como ATRASADO os emprestimos vencidos.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EmprestimoScheduler {

    private final EmprestimoService emprestimoService;

    @Scheduled(cron = "0 5 0 * * *")
    public void marcarAtrasados() {
        int alterados = emprestimoService.atualizarAtrasados();
        if (alterados > 0) {
            log.info("Scheduler: {} emprestimo(s) marcados como ATRASADO", alterados);
        }
    }
}
