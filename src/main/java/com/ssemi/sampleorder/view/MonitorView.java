package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.service.MonitorService;
import com.ssemi.sampleorder.util.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * 모니터링 관련 콘솔 입출력 뷰.
 * 주문 현황 통계와 시료별 재고 상태를 출력한다.
 */
@Component
@RequiredArgsConstructor
public class MonitorView {

    private final Scanner scanner;

    /**
     * 상태별 주문 건수 통계를 출력한다.
     *
     * @param stats OrderStatus → 건수 맵
     */
    public void showOrderStats(Map<OrderStatus, Integer> stats) {
        System.out.println(AnsiColors.BOLD_WHITE + "[ 주문 현황 ]" + AnsiColors.RESET);
        stats.forEach((status, count) ->
            System.out.printf("  %-12s : %s%d건%s%n",
                status, statusColor(status), count, AnsiColors.RESET));
    }

    /**
     * 시료별 재고 현황 목록을 출력한다.
     *
     * @param statuses 시료별 재고 상태 DTO 목록
     */
    public void showStockStatuses(List<MonitorService.StockStatusDto> statuses) {
        System.out.println(AnsiColors.BOLD_WHITE + "[ 재고 현황 ]" + AnsiColors.RESET);
        System.out.printf("%-10s %-25s %-8s %-8s %-8s%n", "시료ID", "이름", "재고", "대기량", "상태");
        System.out.println(AnsiColors.DARK_GRAY + "-".repeat(65) + AnsiColors.RESET);
        for (MonitorService.StockStatusDto dto : statuses) {
            System.out.printf("%-10s %-25s %-8d %-8d %s%n",
                dto.getSampleId(), dto.getName(),
                dto.getStock(), dto.getPendingQty(),
                AnsiColors.stockStatus(dto.getStatus()));
        }
    }

    /**
     * 에러 메시지를 출력한다.
     *
     * @param message 출력할 에러 메시지
     */
    public void showError(String message) {
        System.out.println(AnsiColors.error(message));
    }

    /**
     * 주문 상태에 따른 ANSI 색상 코드를 반환한다.
     *
     * @param status 주문 상태
     * @return 해당 상태의 ANSI 색상 코드
     */
    private String statusColor(OrderStatus status) {
        return switch (status) {
            case RESERVED  -> AnsiColors.YELLOW;
            case CONFIRMED -> AnsiColors.GREEN;
            case PRODUCING -> AnsiColors.YELLOW;
            case RELEASE   -> AnsiColors.DARK_GRAY;
            default        -> AnsiColors.RESET;
        };
    }
}
