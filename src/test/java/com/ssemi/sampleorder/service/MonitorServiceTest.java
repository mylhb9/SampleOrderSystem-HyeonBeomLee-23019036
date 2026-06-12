package com.ssemi.sampleorder.service;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.repository.OrderRepository;
import com.ssemi.sampleorder.repository.SampleRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@DisplayName("MonitorService 단위 테스트")
class MonitorServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private SampleRepository sampleRepository;
    @InjectMocks private MonitorService monitorService;

    @BeforeEach
    void setUp() { MockitoAnnotations.openMocks(this); }

    @Test @DisplayName("상태별 주문 건수를 집계한다 (REJECTED 제외)")
    void getOrderStats_returnsCountPerStatus() {
        given(orderRepository.countByStatus(OrderStatus.RESERVED)).willReturn(3);
        given(orderRepository.countByStatus(OrderStatus.CONFIRMED)).willReturn(5);
        given(orderRepository.countByStatus(OrderStatus.PRODUCING)).willReturn(2);
        given(orderRepository.countByStatus(OrderStatus.RELEASE)).willReturn(10);

        Map<OrderStatus, Integer> stats = monitorService.getOrderStats();

        assertThat(stats).containsKeys(OrderStatus.RESERVED, OrderStatus.CONFIRMED,
                OrderStatus.PRODUCING, OrderStatus.RELEASE);
        assertThat(stats).doesNotContainKey(OrderStatus.REJECTED);
        assertThat(stats.get(OrderStatus.RESERVED)).isEqualTo(3);
    }

    @Test @DisplayName("재고 0이면 재고 상태 고갈")
    void getStockStatuses_stockZero_exhausted() {
        Sample sample = Sample.builder().sampleId("S-001").name("웨이퍼")
                .avgProdTime(1.0).yield(0.9).stock(0).build();
        given(sampleRepository.findAll()).willReturn(List.of(sample));
        given(orderRepository.findByStatus(any())).willReturn(List.of());

        List<MonitorService.StockStatusDto> result = monitorService.getStockStatuses();

        assertThat(result.get(0).getStatus()).isEqualTo("고갈");
    }

    @Test @DisplayName("재고가 주문 합산보다 부족하면 부족")
    void getStockStatuses_stockLessThanPending_short() {
        Sample sample = Sample.builder().sampleId("S-001").name("웨이퍼")
                .avgProdTime(1.0).yield(0.9).stock(5).build();
        Order order = Order.builder().orderId("ORD-001").sampleId("S-001")
                .customerName("고객A").quantity(20).status(OrderStatus.RESERVED)
                .createdAt(LocalDateTime.now()).build();
        given(sampleRepository.findAll()).willReturn(List.of(sample));
        given(orderRepository.findByStatus(OrderStatus.RESERVED)).willReturn(List.of(order));
        given(orderRepository.findByStatus(OrderStatus.CONFIRMED)).willReturn(List.of());
        given(orderRepository.findByStatus(OrderStatus.PRODUCING)).willReturn(List.of());

        assertThat(monitorService.getStockStatuses().get(0).getStatus()).isEqualTo("부족");
    }

    @Test @DisplayName("재고가 주문 합산 이상이면 여유")
    void getStockStatuses_sufficientStock_ok() {
        Sample sample = Sample.builder().sampleId("S-001").name("웨이퍼")
                .avgProdTime(1.0).yield(0.9).stock(100).build();
        Order order = Order.builder().orderId("ORD-001").sampleId("S-001")
                .customerName("고객A").quantity(20).status(OrderStatus.RESERVED)
                .createdAt(LocalDateTime.now()).build();
        given(sampleRepository.findAll()).willReturn(List.of(sample));
        given(orderRepository.findByStatus(OrderStatus.RESERVED)).willReturn(List.of(order));
        given(orderRepository.findByStatus(OrderStatus.CONFIRMED)).willReturn(List.of());
        given(orderRepository.findByStatus(OrderStatus.PRODUCING)).willReturn(List.of());

        assertThat(monitorService.getStockStatuses().get(0).getStatus()).isEqualTo("여유");
    }
}
