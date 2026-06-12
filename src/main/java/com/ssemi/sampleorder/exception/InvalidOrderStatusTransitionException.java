package com.ssemi.sampleorder.exception;

import com.ssemi.sampleorder.model.OrderStatus;

/**
 * 허용되지 않는 주문 상태 전이 시도 시 발생하는 예외.
 * Order.changeStatus()에서 canTransitionTo() 검증 실패 시 던진다.
 */
public class InvalidOrderStatusTransitionException extends RuntimeException {
    public InvalidOrderStatusTransitionException(OrderStatus from, OrderStatus to) {
        super(String.format("허용되지 않는 상태 전이입니다: %s → %s", from, to));
    }
}
