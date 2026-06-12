package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.service.OrderService;
import com.ssemi.sampleorder.view.OrderView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 주문 관련 사용자 요청을 처리하는 컨트롤러.
 * View로부터 입력을 위임받아 OrderService에 전달하고 결과를 View에 반환한다.
 */
@Component
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderView orderView;

    /**
     * 주문을 접수한다.
     * View로부터 시료 ID, 고객명, 수량을 입력받아 OrderService.place()를 호출한다.
     * 예외 발생 시 View의 에러 출력 메서드로 위임한다.
     */
    public void placeOrder() {
        try {
            String[] inputs = orderView.inputOrderInfo();
            Order order = orderService.place(inputs[0], inputs[1], Integer.parseInt(inputs[2]));
            orderView.showOrderCreated(order);
        } catch (Exception e) {
            orderView.showError(e.getMessage());
        }
    }

    /**
     * 접수 대기(RESERVED) 주문 목록을 보여주고 승인 또는 거절 처리한다.
     * 대기 주문이 없으면 안내 메시지를 출력한다.
     * 예외 발생 시 View의 에러 출력 메서드로 위임한다.
     */
    public void approveOrRejectMenu() {
        List<Order> reservedOrders = orderService.findByStatus(OrderStatus.RESERVED);
        if (reservedOrders.isEmpty()) {
            orderView.showNoReservedOrders();
            return;
        }
        orderView.showReservedOrders(reservedOrders);
        int[] choice = orderView.inputApproveOrRejectChoice(reservedOrders.size());
        Order selected = reservedOrders.get(choice[0] - 1);
        try {
            if (choice[1] == 1) {
                orderService.approve(selected.getOrderId());
                orderView.showApproved(selected.getOrderId());
            } else {
                orderService.reject(selected.getOrderId());
                orderView.showRejected(selected.getOrderId());
            }
        } catch (Exception e) {
            orderView.showError(e.getMessage());
        }
    }
}
