package com.ssemi.sampleorder.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 생산 큐 자동 완료 스케줄러.
 * 매 분마다 최선두 항목의 estimatedMinutes 경과 여부를 확인하여 자동 완료 처리한다.
 */
@Component
public class ProductionScheduler {

    private final ProductionService productionService;
    private final Clock clock;

    public ProductionScheduler(ProductionService productionService, Clock clock) {
        this.productionService = productionService;
        this.clock = clock;
    }

    @Scheduled(fixedDelay = 60_000)
    public void checkAndComplete() {
        productionService.getCurrentItem().ifPresent(item -> {
            long elapsed = Duration.between(item.getQueuedAt(), LocalDateTime.now(clock)).toMinutes();
            if (elapsed >= item.getEstimatedMinutes()) {
                productionService.completeCurrentProduction();
            }
        });
    }
}
