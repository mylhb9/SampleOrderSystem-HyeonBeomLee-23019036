package com.ssemi.sampleorder.exception;

/**
 * 존재하지 않는 주문 ID 조회 시 발생하는 예외.
 */
public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String orderId) {
        super("주문을 찾을 수 없습니다: " + orderId);
    }
}
