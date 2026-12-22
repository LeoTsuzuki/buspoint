package com.buspoint.viagem;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Verifica a cada minuto as viagens pendentes que passaram do prazo de início
@Component
public class ViagemExpiracaoJob {

    private final ViagemService viagemService;

    public ViagemExpiracaoJob(ViagemService viagemService) {
        this.viagemService = viagemService;
    }

    @Scheduled(fixedDelay = 60_000)
    public void marcarNaoRealizadas() {
        viagemService.marcarViagensNaoRealizadas();
    }
}
