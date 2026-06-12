package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.service.MonitorService;
import com.ssemi.sampleorder.view.MonitorView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Map;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@DisplayName("MonitorController 단위 테스트")
class MonitorControllerTest {

    @Mock
    private MonitorService monitorService;

    @Mock
    private MonitorView monitorView;

    @InjectMocks
    private MonitorController monitorController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("showMonitor: Service로부터 통계와 재고 현황을 조회하여 View에 전달한다")
    void showMonitor_delegatesToServiceAndView() {
        // given
        Map<OrderStatus, Integer> stats = Map.of(OrderStatus.RESERVED, 2);
        List<MonitorService.StockStatusDto> statuses = List.of(
            new MonitorService.StockStatusDto("S-001", "웨이퍼", 100, 20, "여유")
        );
        given(monitorService.getOrderStats()).willReturn(stats);
        given(monitorService.getStockStatuses()).willReturn(statuses);

        // when
        monitorController.showMonitor();

        // then
        then(monitorView).should().showOrderStats(stats);
        then(monitorView).should().showStockStatuses(statuses);
    }
}
