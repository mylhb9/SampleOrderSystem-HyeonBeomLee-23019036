package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.service.OrderService;
import com.ssemi.sampleorder.view.ReleaseView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 출고 관련 사용자 요청을 처리하는 컨트롤러.
 * CONFIRMED 상태 주문 목록을 보여주고 출고 처리를 수행한다.
 */
@Component
@RequiredArgsConstructor
public class ReleaseController {

    private final OrderService orderService;
    private final ReleaseView releaseView;

    /**
     * 출고 가능(CONFIRMED) 주문 목록을 보여주고 선택 주문을 출고 처리한다.
     * 출고 대기 주문이 없으면 안내 메시지를 출력한다.
     * 예외 발생 시 View의 에러 출력 메서드로 위임한다.
     */
    public void processRelease() {
        List<Order> confirmed = orderService.findByStatus(OrderStatus.CONFIRMED);
        if (confirmed.isEmpty()) {
            releaseView.showNoConfirmedOrders();
            return;
        }
        releaseView.showConfirmedOrders(confirmed);
        int idx = releaseView.inputReleaseChoice(confirmed.size());
        Order selected = confirmed.get(idx - 1);
        try {
            orderService.release(selected.getOrderId());
            releaseView.showReleased(selected);
        } catch (Exception e) {
            releaseView.showError(e.getMessage());
        }
    }
}
