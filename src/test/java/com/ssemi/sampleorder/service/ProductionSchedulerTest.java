package com.ssemi.sampleorder.service;

import com.ssemi.sampleorder.model.ProductionQueueItem;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.time.*;
import java.util.Optional;

import static org.mockito.BDDMockito.*;
import static org.mockito.Mockito.never;

@DisplayName("ProductionScheduler 단위 테스트")
class ProductionSchedulerTest {

    @Mock private ProductionService productionService;
    private ProductionScheduler scheduler;

    private static final LocalDateTime BASE_TIME =
            LocalDateTime.of(2024, 1, 1, 12, 0, 0);

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Nested
    @DisplayName("checkAndComplete()")
    class CheckAndComplete {

        @Test
        @DisplayName("estimatedMinutes가 경과했으면 completeCurrentProduction()을 호출한다")
        void checkAndComplete_whenElapsed_callsComplete() {
            // given
            ProductionQueueItem item = ProductionQueueItem.builder()
                    .orderId("ORD-20240101-0001")
                    .sampleId("S-001")
                    .actualProdQty(10)
                    .estimatedMinutes(30.0)
                    .queuedAt(BASE_TIME)
                    .build();
            given(productionService.getCurrentItem()).willReturn(Optional.of(item));

            // 현재 시각 = queuedAt + 30분 (정확히 경과)
            Clock clock = Clock.fixed(
                    BASE_TIME.plusMinutes(30).toInstant(ZoneOffset.UTC),
                    ZoneOffset.UTC);
            scheduler = new ProductionScheduler(productionService, clock);

            // when
            scheduler.checkAndComplete();

            // then
            then(productionService).should(times(1)).completeCurrentProduction();
        }

        @Test
        @DisplayName("estimatedMinutes가 아직 경과하지 않았으면 completeCurrentProduction()을 호출하지 않는다")
        void checkAndComplete_whenNotElapsed_doesNotComplete() {
            // given
            ProductionQueueItem item = ProductionQueueItem.builder()
                    .orderId("ORD-20240101-0002")
                    .sampleId("S-001")
                    .actualProdQty(10)
                    .estimatedMinutes(30.0)
                    .queuedAt(BASE_TIME)
                    .build();
            given(productionService.getCurrentItem()).willReturn(Optional.of(item));

            // 현재 시각 = queuedAt + 29분 (1분 부족)
            Clock clock = Clock.fixed(
                    BASE_TIME.plusMinutes(29).toInstant(ZoneOffset.UTC),
                    ZoneOffset.UTC);
            scheduler = new ProductionScheduler(productionService, clock);

            // when
            scheduler.checkAndComplete();

            // then
            then(productionService).should(never()).completeCurrentProduction();
        }

        @Test
        @DisplayName("큐가 비어있으면 completeCurrentProduction()을 호출하지 않는다")
        void checkAndComplete_whenQueueEmpty_doesNotComplete() {
            // given
            given(productionService.getCurrentItem()).willReturn(Optional.empty());

            Clock clock = Clock.fixed(
                    BASE_TIME.toInstant(ZoneOffset.UTC),
                    ZoneOffset.UTC);
            scheduler = new ProductionScheduler(productionService, clock);

            // when
            scheduler.checkAndComplete();

            // then
            then(productionService).should(never()).completeCurrentProduction();
        }
    }
}
