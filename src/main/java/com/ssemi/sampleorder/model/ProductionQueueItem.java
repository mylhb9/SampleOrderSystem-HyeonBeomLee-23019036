package com.ssemi.sampleorder.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 생산 큐 항목 도메인 모델.
 *
 * estimatedMinutes 계산 공식 (PRD 7.4 기준):
 *   actualProdQty   = ceil(deficitQty / (yield * PRODUCTION_SAFETY_FACTOR))
 *   estimatedMinutes = avgProdTime * actualProdQty
 *
 * 위 계산은 Service 레이어에서 수행하며, 이 모델은 계산 결과를 보관한다.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductionQueueItem {
    /** 연관 주문 번호 */
    private String orderId;

    /** 생산 대상 시료 ID */
    private String sampleId;

    /** 재고 부족 수량 (주문 수량 - 현재 재고) */
    private int deficitQty;

    /** 실제 생산 착수 수량 (수율·안전계수 반영) */
    private int actualProdQty;

    /**
     * 예상 생산 시간 (분 단위).
     * PRD 7.4 공식: avgProdTime * actualProdQty
     * double 타입 사용 (PRD 7.3의 int 타입은 오류로 확인됨).
     */
    private double estimatedMinutes;

    /** 큐 등록 시각 */
    private LocalDateTime queuedAt;
}
