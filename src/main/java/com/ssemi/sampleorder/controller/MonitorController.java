package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.service.MonitorService;
import com.ssemi.sampleorder.view.MonitorView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 모니터링 관련 사용자 요청을 처리하는 컨트롤러.
 * MonitorService로부터 주문 통계 및 재고 현황을 조회하여 View에 전달한다.
 */
@Component
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;
    private final MonitorView monitorView;

    /**
     * 주문 통계 및 시료별 재고 현황을 출력한다.
     */
    public void showMonitor() {
        monitorView.showOrderStats(monitorService.getOrderStats());
        monitorView.showStockStatuses(monitorService.getStockStatuses());
    }
}
