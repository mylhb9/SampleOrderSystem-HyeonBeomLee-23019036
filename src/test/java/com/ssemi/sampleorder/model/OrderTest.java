package com.ssemi.sampleorder.model;

import com.ssemi.sampleorder.exception.InvalidOrderStatusTransitionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Order 도메인 모델 테스트")
class OrderTest {

    private Order givenReservedOrder() {
        return Order.builder()
                .orderId("ORD-20260612-0001")
                .sampleId("S-001")
                .customerName("고객A")
                .quantity(30)
                .status(OrderStatus.RESERVED)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("changeStatus: RESERVED → CONFIRMED 유효 전이 성공")
    void changeStatus_reservedToConfirmed_succeeds() {
        // given
        Order order = givenReservedOrder();

        // when
        order.changeStatus(OrderStatus.CONFIRMED);

        // then
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    @DisplayName("changeStatus: 허용되지 않는 전이 시 InvalidOrderStatusTransitionException 발생")
    void changeStatus_invalidTransition_throwsException() {
        // given
        Order order = Order.builder()
                .orderId("ORD-20260612-0001")
                .sampleId("S-001")
                .customerName("고객A")
                .quantity(30)
                .status(OrderStatus.CONFIRMED)
                .createdAt(LocalDateTime.now())
                .build();

        // when & then
        assertThatThrownBy(() -> order.changeStatus(OrderStatus.RESERVED))
                .isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessageContaining("허용되지 않는 상태 전이");
    }
}
