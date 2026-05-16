package com.example.sirh.modules.organization.scheduler;

import com.example.sirh.modules.organization.service.AffectationAgentPosteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AffectationExpirationScheduler {

    private final AffectationAgentPosteService affectationService;

    @Scheduled(cron = "0 0 1 * * *")
    public void clotureExpiredAffectations() {
        log.info("Scheduled task: clôture des affectations expirées...");
        affectationService.clotureExpiredAffectations();
        log.info("Scheduled task: clôture terminée.");
    }
}
