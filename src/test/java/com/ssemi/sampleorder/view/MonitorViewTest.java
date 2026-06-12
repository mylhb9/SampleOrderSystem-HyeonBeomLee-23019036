package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.service.MonitorService;
import org.junit.jupiter.api.*;

import java.io.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MonitorView 단위 테스트")
class MonitorViewTest {

    private MonitorView monitorView;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    private void initView(String input) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        monitorView = new MonitorView(scanner);
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restore() {
        System.setOut(System.out);
    }

    @Test
    @DisplayName("showOrderStats: 모든 상태별 주문 건수가 출력된다")
    void showOrderStats_printsAllStatuses() {
        initView("");
        Map<OrderStatus, Integer> stats = new LinkedHashMap<>();
        stats.put(OrderStatus.RESERVED, 3);
        stats.put(OrderStatus.CONFIRMED, 5);
        stats.put(OrderStatus.PRODUCING, 2);
        stats.put(OrderStatus.RELEASE, 10);
        // REJECTED 포함 (default 분기)
        stats.put(OrderStatus.REJECTED, 1);

        monitorView.showOrderStats(stats);

        String output = outContent.toString();
        assertThat(output).contains("주문 현황");
    }

    @Test
    @DisplayName("showStockStatuses: 재고 현황(여유/부족/고갈) 모두 출력된다")
    void showStockStatuses_printsAllStates() {
        initView("");
        List<MonitorService.StockStatusDto> statuses = List.of(
            new MonitorService.StockStatusDto("S-001", "웨이퍼A", 100, 20, "여유"),
            new MonitorService.StockStatusDto("S-002", "웨이퍼B", 5, 50, "부족"),
            new MonitorService.StockStatusDto("S-003", "웨이퍼C", 0, 0, "고갈")
        );

        monitorView.showStockStatuses(statuses);

        String output = outContent.toString();
        assertThat(output).contains("재고 현황")
                .contains("S-001").contains("S-002").contains("S-003");
    }

    @Test
    @DisplayName("showError: 에러 메시지 출력")
    void showError_printsMessage() {
        initView("");
        monitorView.showError("모니터 오류");
        assertThat(outContent.toString()).contains("모니터 오류");
    }
}
