package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.service.OrderService;
import com.ssemi.sampleorder.view.OrderView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

@DisplayName("OrderController 단위 테스트")
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private OrderView orderView;

    @InjectMocks
    private OrderController orderController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /** 테스트용 RESERVED 주문 픽스처 */
    private Order givenReservedOrder() {
        return Order.builder()
                .orderId("ORD-20260612-0001")
                .sampleId("S-001")
                .customerName("고객A")
                .quantity(10)
                .status(OrderStatus.RESERVED)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("placeOrder: View 입력 → Service 전달 → 성공 출력")
    void placeOrder_success() {
        // given
        given(orderView.inputOrderInfo()).willReturn(new String[]{"S-001", "고객A", "10"});
        given(orderService.place("S-001", "고객A", 10)).willReturn(givenReservedOrder());

        // when
        orderController.placeOrder();

        // then
        then(orderService).should().place("S-001", "고객A", 10);
        then(orderView).should().showOrderCreated(any(Order.class));
    }

    @Test
    @DisplayName("approveOrRejectMenu: RESERVED 주문 없으면 안내 메시지 출력")
    void approveOrRejectMenu_noReserved_showsEmpty() {
        // given
        given(orderService.findByStatus(OrderStatus.RESERVED)).willReturn(List.of());

        // when
        orderController.approveOrRejectMenu();

        // then
        then(orderView).should().showNoReservedOrders();
    }

    @Test
    @DisplayName("approveOrRejectMenu: 승인 선택 시 approve 호출")
    void approveOrRejectMenu_approve_callsApprove() {
        // given
        given(orderService.findByStatus(OrderStatus.RESERVED)).willReturn(List.of(givenReservedOrder()));
        given(orderView.inputApproveOrRejectChoice(1)).willReturn(new int[]{1, 1});

        // when
        orderController.approveOrRejectMenu();

        // then
        then(orderService).should().approve("ORD-20260612-0001");
    }

    @Test
    @DisplayName("approveOrRejectMenu: 거절 선택 시 reject 호출")
    void approveOrRejectMenu_reject_callsReject() {
        // given
        given(orderService.findByStatus(OrderStatus.RESERVED)).willReturn(List.of(givenReservedOrder()));
        given(orderView.inputApproveOrRejectChoice(1)).willReturn(new int[]{1, 2});

        // when
        orderController.approveOrRejectMenu();

        // then
        then(orderService).should().reject("ORD-20260612-0001");
    }

    @Test
    @DisplayName("placeOrder: Service 예외 발생 시 View에 에러 출력")
    void placeOrder_serviceThrows_showsError() {
        // given
        given(orderView.inputOrderInfo()).willReturn(new String[]{"S-999", "고객A", "10"});
        willThrow(new RuntimeException("존재하지 않는 시료")).given(orderService).place(anyString(), anyString(), any(Integer.class));

        // when
        orderController.placeOrder();

        // then
        then(orderView).should().showError("존재하지 않는 시료");
    }

    @Test
    @DisplayName("approveOrRejectMenu: 승인 처리 중 예외 발생 시 View에 에러 출력")
    void approveOrRejectMenu_approveThrows_showsError() {
        // given
        given(orderService.findByStatus(OrderStatus.RESERVED)).willReturn(List.of(givenReservedOrder()));
        given(orderView.inputApproveOrRejectChoice(1)).willReturn(new int[]{1, 1});
        willThrow(new RuntimeException("승인 오류")).given(orderService).approve(anyString());

        // when
        orderController.approveOrRejectMenu();

        // then
        then(orderView).should().showError("승인 오류");
    }

    @Test
    @DisplayName("approveOrRejectMenu: 거절 처리 후 showRejected 호출")
    void approveOrRejectMenu_reject_showsRejected() {
        // given
        given(orderService.findByStatus(OrderStatus.RESERVED)).willReturn(List.of(givenReservedOrder()));
        given(orderView.inputApproveOrRejectChoice(1)).willReturn(new int[]{1, 2});

        // when
        orderController.approveOrRejectMenu();

        // then
        then(orderView).should().showRejected("ORD-20260612-0001");
    }

    @Test
    @DisplayName("approveOrRejectMenu: 승인 처리 후 showApproved 호출")
    void approveOrRejectMenu_approve_showsApproved() {
        // given
        given(orderService.findByStatus(OrderStatus.RESERVED)).willReturn(List.of(givenReservedOrder()));
        given(orderView.inputApproveOrRejectChoice(1)).willReturn(new int[]{1, 1});

        // when
        orderController.approveOrRejectMenu();

        // then
        then(orderView).should().showApproved("ORD-20260612-0001");
    }
}
