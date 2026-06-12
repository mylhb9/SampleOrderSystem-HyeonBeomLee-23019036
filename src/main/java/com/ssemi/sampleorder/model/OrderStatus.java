package com.ssemi.sampleorder.model;

import java.util.Set;

/**
 * 주문 상태 열거형.
 * 각 상수가 canTransitionTo()를 직접 구현하여 허용된 전이만 반환한다.
 *
 * 허용 전이:
 *   RESERVED  → CONFIRMED, PRODUCING, REJECTED
 *   PRODUCING → CONFIRMED
 *   CONFIRMED → RELEASE
 *   RELEASE   → (없음)
 *   REJECTED  → (없음)
 */
public enum OrderStatus {

    RESERVED {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return Set.of(CONFIRMED, PRODUCING, REJECTED).contains(next);
        }
    },
    PRODUCING {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return next == CONFIRMED;
        }
    },
    CONFIRMED {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return next == RELEASE;
        }
    },
    RELEASE {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return false;
        }
    },
    REJECTED {
        @Override
        public boolean canTransitionTo(OrderStatus next) {
            return false;
        }
    };

    /**
     * 현재 상태에서 next 상태로 전이가 허용되는지 반환한다.
     *
     * @param next 전이 대상 상태
     * @return 허용이면 true, 금지이면 false
     */
    public abstract boolean canTransitionTo(OrderStatus next);
}
