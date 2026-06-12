package com.ssemi.sampleorder.service;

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
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@DisplayName("ProductionService 단위 테스트")
class ProductionServiceTest {

    @Mock private ProductionQueueRepository queueRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private SampleRepository sampleRepository;
    @InjectMocks private ProductionService productionService;

    @BeforeEach
    void setUp() { MockitoAnnotations.openMocks(this); }

    @Test @DisplayName("생산 완료 처리: 큐 제거 + CONFIRMED 전환 + 재고 업데이트")
    void completeCurrentProduction_success() {
        ProductionQueueItem item = ProductionQueueItem.builder()
                .orderId("ORD-001").sampleId("S-001")
                .deficitQty(40).actualProdQty(50)
                .estimatedMinutes(50.0).queuedAt(LocalDateTime.now()).build();
        Sample sample = Sample.builder()
                .sampleId("S-001").name("웨이퍼").avgProdTime(1.0).yield(0.9).stock(10).build();
        Order order = Order.builder()
                .orderId("ORD-001").sampleId("S-001").customerName("고객A")
                .quantity(50).status(OrderStatus.PRODUCING).createdAt(LocalDateTime.now()).build();

        given(queueRepository.peek()).willReturn(Optional.of(item));
        given(sampleRepository.findById("S-001")).willReturn(Optional.of(sample));
        given(orderRepository.findById("ORD-001")).willReturn(Optional.of(order));

        productionService.completeCurrentProduction();

        then(sampleRepository).should().updateStock("S-001", 10); // 10 + 50 - 50
        then(queueRepository).should().deleteByOrderId("ORD-001");
        then(orderRepository).should().updateStatus("ORD-001", OrderStatus.CONFIRMED);
    }

    @Test @DisplayName("생산 큐 비어있으면 아무것도 하지 않는다")
    void completeCurrentProduction_emptyQueue_noOp() {
        given(queueRepository.peek()).willReturn(Optional.empty());
        productionService.completeCurrentProduction();
        then(orderRepository).shouldHaveNoInteractions();
    }

    @Test @DisplayName("getQueue는 FIFO 순서 리스트를 반환한다")
    void getQueue_returnsFifoList() {
        List<ProductionQueueItem> items = List.of(
            ProductionQueueItem.builder().orderId("ORD-001").sampleId("S-001")
                    .deficitQty(10).actualProdQty(12).estimatedMinutes(12.0)
                    .queuedAt(LocalDateTime.now().minusMinutes(5)).build()
        );
        given(queueRepository.findAllOrderedByQueuedAt()).willReturn(items);
        assertThat(productionService.getQueue()).hasSize(1);
    }

    @Test @DisplayName("getCurrentItem은 큐의 최선두 항목을 반환한다")
    void getCurrentItem_returnsHead() {
        ProductionQueueItem item = ProductionQueueItem.builder()
                .orderId("ORD-001").sampleId("S-001")
                .deficitQty(10).actualProdQty(12).estimatedMinutes(12.0)
                .queuedAt(LocalDateTime.now()).build();
        given(queueRepository.peek()).willReturn(java.util.Optional.of(item));
        assertThat(productionService.getCurrentItem()).isPresent();
    }
}
