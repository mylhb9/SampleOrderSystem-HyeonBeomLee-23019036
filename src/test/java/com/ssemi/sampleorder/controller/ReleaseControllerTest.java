package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.service.OrderService;
import com.ssemi.sampleorder.view.ReleaseView;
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

@DisplayName("ReleaseController 단위 테스트")
class ReleaseControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private ReleaseView releaseView;

    @InjectMocks
    private ReleaseController releaseController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /** 테스트용 CONFIRMED 주문 픽스처 */
    private Order givenConfirmedOrder() {
        return Order.builder()
                .orderId("ORD-20260612-0001")
                .sampleId("S-001")
                .customerName("고객A")
                .quantity(10)
                .status(OrderStatus.CONFIRMED)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("processRelease: CONFIRMED 주문 없으면 안내 메시지 출력")
    void processRelease_noConfirmed_showsEmpty() {
        // given
        given(orderService.findByStatus(OrderStatus.CONFIRMED)).willReturn(List.of());

        // when
        releaseController.processRelease();

        // then
        then(releaseView).should().showNoConfirmedOrders();
    }

    @Test
    @DisplayName("processRelease: 출고 선택 시 release 호출 + 완료 출력")
    void processRelease_selected_callsReleaseAndShowResult() {
        // given
        given(orderService.findByStatus(OrderStatus.CONFIRMED)).willReturn(List.of(givenConfirmedOrder()));
        given(releaseView.inputReleaseChoice(1)).willReturn(1);

        // when
        releaseController.processRelease();

        // then
        then(orderService).should().release("ORD-20260612-0001");
        then(releaseView).should().showReleased(any(Order.class));
    }

    @Test
    @DisplayName("processRelease: 출고 처리 중 예외 발생 시 View에 에러 출력")
    void processRelease_exceptionOnRelease_showsError() {
        // given
        given(orderService.findByStatus(OrderStatus.CONFIRMED)).willReturn(List.of(givenConfirmedOrder()));
        given(releaseView.inputReleaseChoice(1)).willReturn(1);
        willThrow(new RuntimeException("출고 처리 오류")).given(orderService).release(anyString());

        // when
        releaseController.processRelease();

        // then
        then(releaseView).should().showError("출고 처리 오류");
    }
}
