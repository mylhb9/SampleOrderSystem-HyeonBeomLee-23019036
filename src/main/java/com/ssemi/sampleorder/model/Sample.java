package com.ssemi.sampleorder.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 반도체 시료 도메인 모델.
 * 시료 ID, 이름, 평균 생산 시간, 수율, 재고 수량을 보유한다.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Sample {
    /** 시료 고유 식별자 */
    private String sampleId;

    /** 시료 이름 */
    private String name;

    /** 시료 1개당 평균 생산 시간 (분 단위) */
    private double avgProdTime;

    /** 생산 수율 (0.0 ~ 1.0) */
    private double yield;

    /** 현재 재고 수량 */
    private int stock;
}
