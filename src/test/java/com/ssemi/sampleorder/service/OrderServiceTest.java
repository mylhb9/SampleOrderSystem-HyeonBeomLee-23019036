package com.ssemi.sampleorder.service;

import com.ssemi.sampleorder.exception.OrderNotFoundException;
import com.ssemi.sampleorder.exception.SampleNotFoundException;
import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.model.ProductionQueueItem;
import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.repository.OrderRepository;
import com.ssemi.sampleorder.repository.ProductionQueueRepository;
import com.ssemi.sampleorder.repository.SampleRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@DisplayName("OrderService 단위 테스트")
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private SampleRepository sampleRepository;
    @Mock private ProductionQueueRepository queueRepository;
    @InjectMocks private OrderService orderService;

    @BeforeEach
    void setUp() { MockitoAnnotations.openMocks(this); }

    private Sample givenSample(int stock) {
        return Sample.builder().sampleId("S-001").name("웨이퍼")
                .avgProdTime(1.0).yield(0.9).stock(stock).build();
    }

    private Order givenReservedOrder(int quantity) {
        return Order.builder().orderId("ORD-20260612-0001")
                .sampleId("S-001").customerName("고객A")
                .quantity(quantity).status(OrderStatus.RESERVED)
                .createdAt(LocalDateTime.now()).build();
    }

    @Nested @DisplayName("주문 접수")
    class Place {

        @Test @DisplayName("유효한 입력으로 RESERVED 주문 생성")
        void place_valid_createsReservedOrder() {
            given(sampleRepository.existsById("S-001")).willReturn(true);
            given(orderRepository.nextSequence()).willReturn(1);
            Order result = orderService.place("S-001", "고객A", 10);
            assertThat(result.getStatus()).isEqualTo(OrderStatus.RESERVED);
            assertThat(result.getOrderId()).startsWith("ORD-");
            then(orderRepository).should().save(any(Order.class));
        }

        @Test @DisplayName("미등록 sampleId로 접수 시 SampleNotFoundException")
        void place_unknownSample_throws() {
            given(sampleRepository.existsById("S-999")).willReturn(false);
            assertThatThrownBy(() -> orderService.place("S-999", "고객A", 10))
                    .isInstanceOf(SampleNotFoundException.class);
        }

        @Test @DisplayName("수량 0 이하이면 IllegalArgumentException")
        void place_zeroQuantity_throws() {
            given(sampleRepository.existsById("S-001")).willReturn(true);
            assertThatThrownBy(() -> orderService.place("S-001", "고객A", 0))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested @DisplayName("주문 승인 — 재고 충분")
    class ApproveWithSufficientStock {

        @Test @DisplayName("재고 충분 시 CONFIRMED 전환 + 재고 차감")
        void approve_sufficientStock_confirmedAndStockDecreased() {
            given(orderRepository.findById("ORD-20260612-0001"))
                    .willReturn(Optional.of(givenReservedOrder(30)));
            given(sampleRepository.findById("S-001"))
                    .willReturn(Optional.of(givenSample(100)));
            orderService.approve("ORD-20260612-0001");
            then(orderRepository).should().updateStatus("ORD-20260612-0001", OrderStatus.CONFIRMED);
            then(sampleRepository).should().updateStock("S-001", 70);
        }
    }

    @Nested @DisplayName("주문 승인 — 재고 부족")
    class ApproveWithInsufficientStock {

        @Test @DisplayName("재고 부족 시 PRODUCING 전환 + 생산 큐 등록")
        void approve_insufficientStock_producingAndEnqueued() {
            given(orderRepository.findById("ORD-20260612-0001"))
                    .willReturn(Optional.of(givenReservedOrder(50)));
            given(sampleRepository.findById("S-001"))
                    .willReturn(Optional.of(givenSample(10)));
            orderService.approve("ORD-20260612-0001");
            then(orderRepository).should().updateStatus("ORD-20260612-0001", OrderStatus.PRODUCING);
            then(queueRepository).should().enqueue(argThat(item -> item.getDeficitQty() == 40));
        }

        @Test @DisplayName("실 생산량 공식: ceil(40 / (0.9 * 0.9)) = ceil(49.38) = 50")
        void approve_actualProdQty_calculatedCorrectly() {
            given(orderRepository.findById("ORD-20260612-0001"))
                    .willReturn(Optional.of(givenReservedOrder(50)));
            given(sampleRepository.findById("S-001"))
                    .willReturn(Optional.of(givenSample(10)));
            orderService.approve("ORD-20260612-0001");
            then(queueRepository).should().enqueue(argThat(item -> item.getActualProdQty() == 50));
        }
    }

    @Nested @DisplayName("주문 거절")
    class Reject {

        @Test @DisplayName("RESERVED → REJECTED 전환")
        void reject_reserved_toRejected() {
            given(orderRepository.findById("ORD-20260612-0001"))
                    .willReturn(Optional.of(givenReservedOrder(10)));
            orderService.reject("ORD-20260612-0001");
            then(orderRepository).should().updateStatus("ORD-20260612-0001", OrderStatus.REJECTED);
        }
    }

    @Nested @DisplayName("출고 처리")
    class Release {

        @Test @DisplayName("CONFIRMED → RELEASE 전환")
        void release_confirmed_toRelease() {
            Order confirmedOrder = Order.builder().orderId("ORD-20260612-0001")
                    .sampleId("S-001").customerName("고객A").quantity(10)
                    .status(OrderStatus.CONFIRMED).createdAt(LocalDateTime.now()).build();
            given(orderRepository.findById("ORD-20260612-0001"))
                    .willReturn(Optional.of(confirmedOrder));
            orderService.release("ORD-20260612-0001");
            then(orderRepository).should().updateStatus("ORD-20260612-0001", OrderStatus.RELEASE);
        }
    }

    @Test @DisplayName("존재하지 않는 주문 ID 조회 시 OrderNotFoundException")
    void approve_unknownOrderId_throws() {
        given(orderRepository.findById("ORD-NOT-EXIST")).willReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.approve("ORD-NOT-EXIST"))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test @DisplayName("reject: 존재하지 않는 주문 ID 시 OrderNotFoundException")
    void reject_unknownOrderId_throws() {
        given(orderRepository.findById("ORD-NOT-EXIST")).willReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.reject("ORD-NOT-EXIST"))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test @DisplayName("release: 존재하지 않는 주문 ID 시 OrderNotFoundException")
    void release_unknownOrderId_throws() {
        given(orderRepository.findById("ORD-NOT-EXIST")).willReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.release("ORD-NOT-EXIST"))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test @DisplayName("findByStatus는 해당 상태 주문 목록을 반환한다")
    void findByStatus_returnsFilteredList() {
        given(orderRepository.findByStatus(OrderStatus.RESERVED))
                .willReturn(List.of(givenReservedOrder(10)));
        assertThat(orderService.findByStatus(OrderStatus.RESERVED)).hasSize(1);
    }

    @Test @DisplayName("findAll은 전체 주문 목록을 반환한다")
    void findAll_returnsAllOrders() {
        given(orderRepository.findAll())
                .willReturn(List.of(givenReservedOrder(10), givenReservedOrder(20)));
        assertThat(orderService.findAll()).hasSize(2);
    }

    @Test @DisplayName("approve: 시료를 찾을 수 없으면 SampleNotFoundException")
    void approve_sampleNotFound_throws() {
        given(orderRepository.findById("ORD-20260612-0001"))
                .willReturn(Optional.of(givenReservedOrder(10)));
        given(sampleRepository.findById("S-001")).willReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.approve("ORD-20260612-0001"))
                .isInstanceOf(SampleNotFoundException.class);
    }
}
