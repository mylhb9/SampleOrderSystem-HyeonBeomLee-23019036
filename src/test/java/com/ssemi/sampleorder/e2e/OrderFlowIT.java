package com.ssemi.sampleorder.e2e;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.repository.OrderRepository;
import com.ssemi.sampleorder.repository.SampleRepository;
import com.ssemi.sampleorder.service.OrderService;
import com.ssemi.sampleorder.service.ProductionService;
import com.ssemi.sampleorder.service.SampleService;
import com.ssemi.sampleorder.service.ProductionScheduler;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = "app.data.dir=./data-e2e-test")
@DisplayName("E2E: 전체 주문 흐름 통합 테스트")
class OrderFlowIT {

    /** CommandLineRunner 루프가 즉시 종료되도록 Scanner를 Mock으로 교체 */
    @MockBean private Scanner scanner;

    /** 스케줄러가 E2E 테스트 도중 자동으로 생산 완료를 트리거하지 않도록 Mock으로 격리 */
    @MockBean private ProductionScheduler productionScheduler;

    @Autowired private SampleService sampleService;
    @Autowired private OrderService orderService;
    @Autowired private ProductionService productionService;
    @Autowired private SampleRepository sampleRepository;
    @Autowired private OrderRepository orderRepository;

    @BeforeEach
    void cleanUp() throws IOException {
        Path dataDir = Path.of("./data-e2e-test");
        if (Files.exists(dataDir)) {
            Files.walk(dataDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        }
        Files.createDirectories(dataDir);
    }

    @AfterAll
    static void tearDown() throws IOException {
        Path dataDir = Path.of("./data-e2e-test");
        if (Files.exists(dataDir)) {
            Files.walk(dataDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        }
    }

    /** 테스트용 시료 등록 헬퍼 */
    private void registerSample(String id, int stock) {
        sampleService.register(Sample.builder()
                .sampleId(id)
                .name("E2E시료-" + id)
                .avgProdTime(1.0)
                .yield(0.9)
                .stock(stock)
                .build());
    }

    @Nested
    @DisplayName("시나리오 1: 재고 충분 → RESERVED → CONFIRMED → RELEASE")
    class Scenario1 {

        @Test
        @DisplayName("재고 충분 주문 승인 후 출고까지 정상 처리")
        void sufficientStock_fullFlow() {
            // given
            registerSample("S-E1-001", 100);
            Order order = orderService.place("S-E1-001", "E2E고객1", 30);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.RESERVED);

            // when: 승인
            orderService.approve(order.getOrderId());

            // then: CONFIRMED 전환 + 재고 차감 확인
            assertThat(orderRepository.findById(order.getOrderId()).get().getStatus())
                    .isEqualTo(OrderStatus.CONFIRMED);
            assertThat(sampleRepository.findById("S-E1-001").get().getStock()).isEqualTo(70);

            // when: 출고
            orderService.release(order.getOrderId());

            // then: RELEASE 전환 확인
            assertThat(orderRepository.findById(order.getOrderId()).get().getStatus())
                    .isEqualTo(OrderStatus.RELEASE);
        }
    }

    @Nested
    @DisplayName("시나리오 2: 재고 부족 → PRODUCING → CONFIRMED → RELEASE")
    class Scenario2 {

        @Test
        @DisplayName("재고 부족 시 생산 완료 후 출고까지 처리")
        void insufficientStock_fullFlow() {
            // given
            registerSample("S-E2-001", 0);
            Order order = orderService.place("S-E2-001", "E2E고객2", 50);

            // when: 승인 (재고 부족 → PRODUCING)
            orderService.approve(order.getOrderId());

            // then: PRODUCING 전환 확인
            assertThat(orderRepository.findById(order.getOrderId()).get().getStatus())
                    .isEqualTo(OrderStatus.PRODUCING);

            // when: 생산 완료 처리
            productionService.completeCurrentProduction();

            // then: CONFIRMED 전환 확인
            assertThat(orderRepository.findById(order.getOrderId()).get().getStatus())
                    .isEqualTo(OrderStatus.CONFIRMED);

            // when: 출고
            orderService.release(order.getOrderId());

            // then: RELEASE 전환 확인
            assertThat(orderRepository.findById(order.getOrderId()).get().getStatus())
                    .isEqualTo(OrderStatus.RELEASE);
        }
    }

    @Nested
    @DisplayName("시나리오 3: 주문 거절")
    class Scenario3 {

        @Test
        @DisplayName("RESERVED 주문 거절 → REJECTED 종결")
        void reject_reservedOrder() {
            // given
            registerSample("S-E3-001", 100);
            Order order = orderService.place("S-E3-001", "거절고객", 10);

            // when
            orderService.reject(order.getOrderId());

            // then
            assertThat(orderRepository.findById(order.getOrderId()).get().getStatus())
                    .isEqualTo(OrderStatus.REJECTED);
        }
    }

    @Nested
    @DisplayName("스케줄러 격리 검증")
    class SchedulerIsolation {

        @Test
        @DisplayName("E2E 컨텍스트에서 ProductionScheduler는 Mock으로 교체되어 자동 완료를 실행하지 않는다")
        void scheduler_doesNotAutoComplete_duringProducingState() {
            // given: 스케줄러가 Mock인지 확인 — 실제 빈이면 테스트 간 간섭 위험
            assertThat(mockingDetails(productionScheduler).isMock()).isTrue();
        }
    }
}
