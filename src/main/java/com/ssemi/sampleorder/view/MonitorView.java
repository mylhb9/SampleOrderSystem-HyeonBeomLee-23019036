package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.service.MonitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * 모니터링 관련 콘솔 입출력 뷰 스텁.
 * 실제 구현 전까지 기본값을 반환한다.
 */
@Component
@RequiredArgsConstructor
public class MonitorView {

    private final Scanner scanner;

    /** 상태별 주문 통계를 출력한다 */
    public void showOrderStats(Map<OrderStatus, Integer> stats) {
    }

    /** 시료별 재고 현황 목록을 출력한다 */
    public void showStockStatuses(List<MonitorService.StockStatusDto> statuses) {
    }

    /** 에러 메시지를 출력한다 */
    public void showError(String message) {
    }
}
