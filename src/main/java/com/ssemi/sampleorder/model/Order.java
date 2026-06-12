package com.ssemi.sampleorder.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 주문 도메인 모델.
 * 주문 상태 전이는 changeStatus()를 통해서만 수행한다.
 *
 * NOTE: InvalidOrderStatusTransitionException은 Phase 4에서 커스텀 예외로 교체 예정.
 *       현재는 IllegalStateException을 임시 사용한다.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    /** 주문 번호 (예: ORD-20240612-0001) */
    private String orderId;

    /** 주문 대상 시료 ID */
    private String sampleId;

    /** 고객 이름 */
    private String customerName;

    /** 주문 수량 */
    private int quantity;

    /** 현재 주문 상태 */
    private OrderStatus status;

    /** 주문 생성 시각 */
    private LocalDateTime createdAt;

    /**
     * 주문 상태를 newStatus로 전이한다.
     * canTransitionTo() 검증 실패 시 IllegalStateException을 던진다.
     *
     * @param newStatus 전이할 목표 상태
     * @throws IllegalStateException 허용되지 않는 상태 전이인 경우
     */
    public void changeStatus(OrderStatus newStatus) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                String.format("허용되지 않는 상태 전이: %s → %s", this.status, newStatus)
            );
        }
        this.status = newStatus;
    }
}
