package com.ssemi.sampleorder.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OrderStatus 상태 전이 테스트")
class OrderStatusTest {

    @Test
    @DisplayName("RESERVED → CONFIRMED 허용")
    void reserved_to_confirmed_allowed() {
        assertThat(OrderStatus.RESERVED.canTransitionTo(OrderStatus.CONFIRMED)).isTrue();
    }

    @Test
    @DisplayName("RESERVED → PRODUCING 허용")
    void reserved_to_producing_allowed() {
        assertThat(OrderStatus.RESERVED.canTransitionTo(OrderStatus.PRODUCING)).isTrue();
    }

    @Test
    @DisplayName("RESERVED → REJECTED 허용")
    void reserved_to_rejected_allowed() {
        assertThat(OrderStatus.RESERVED.canTransitionTo(OrderStatus.REJECTED)).isTrue();
    }

    @Test
    @DisplayName("PRODUCING → CONFIRMED 허용")
    void producing_to_confirmed_allowed() {
        assertThat(OrderStatus.PRODUCING.canTransitionTo(OrderStatus.CONFIRMED)).isTrue();
    }

    @Test
    @DisplayName("CONFIRMED → RELEASE 허용")
    void confirmed_to_release_allowed() {
        assertThat(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.RELEASE)).isTrue();
    }

    @Test
    @DisplayName("CONFIRMED → RESERVED 금지")
    void confirmed_to_reserved_forbidden() {
        assertThat(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.RESERVED)).isFalse();
    }

    @Test
    @DisplayName("RELEASE → CONFIRMED 금지")
    void release_to_confirmed_forbidden() {
        assertThat(OrderStatus.RELEASE.canTransitionTo(OrderStatus.CONFIRMED)).isFalse();
    }

    @Test
    @DisplayName("REJECTED → 모든 상태 전이 금지")
    void rejected_to_any_forbidden() {
        for (OrderStatus next : OrderStatus.values()) {
            assertThat(OrderStatus.REJECTED.canTransitionTo(next)).isFalse();
        }
    }

    @Test
    @DisplayName("PRODUCING → RELEASE 금지")
    void producing_to_release_forbidden() {
        assertThat(OrderStatus.PRODUCING.canTransitionTo(OrderStatus.RELEASE)).isFalse();
    }

    @Test
    @DisplayName("PRODUCING → 모든 상태 중 CONFIRMED만 허용")
    void producing_onlyConfirmedAllowed() {
        for (OrderStatus next : OrderStatus.values()) {
            if (next == OrderStatus.CONFIRMED) {
                assertThat(OrderStatus.PRODUCING.canTransitionTo(next)).isTrue();
            } else {
                assertThat(OrderStatus.PRODUCING.canTransitionTo(next)).isFalse();
            }
        }
    }
}
