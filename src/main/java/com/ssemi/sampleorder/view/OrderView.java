package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

/**
 * 주문 관련 콘솔 입출력 뷰 스텁.
 * 실제 구현 전까지 기본값을 반환한다.
 */
@Component
@RequiredArgsConstructor
public class OrderView {

    private final Scanner scanner;

    /** 주문 정보(시료ID, 고객명, 수량)를 입력받는다 */
    public String[] inputOrderInfo() {
        return new String[]{"", "", "0"};
    }

    /** 주문 생성 완료 메시지를 출력한다 */
    public void showOrderCreated(Order order) {
    }

    /** 접수 대기(RESERVED) 주문 목록을 출력한다 */
    public void showReservedOrders(List<Order> orders) {
    }

    /** 접수 대기 주문이 없음을 안내한다 */
    public void showNoReservedOrders() {
    }

    /**
     * 승인/거절 대상 선택값을 입력받는다.
     *
     * @param size 목록 크기
     * @return int[]{선택번호(1-based), 처리구분(1=승인, 2=거절)}
     */
    public int[] inputApproveOrRejectChoice(int size) {
        return new int[]{1, 1};
    }

    /** 승인 완료 메시지를 출력한다 */
    public void showApproved(String orderId) {
    }

    /** 거절 완료 메시지를 출력한다 */
    public void showRejected(String orderId) {
    }

    /** 에러 메시지를 출력한다 */
    public void showError(String message) {
    }
}
