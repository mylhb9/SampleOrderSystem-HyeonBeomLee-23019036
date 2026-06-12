package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

/**
 * 출고 관련 콘솔 입출력 뷰 스텁.
 * 실제 구현 전까지 기본값을 반환한다.
 */
@Component
@RequiredArgsConstructor
public class ReleaseView {

    private final Scanner scanner;

    /** CONFIRMED 상태 주문 목록을 출력한다 */
    public void showConfirmedOrders(List<Order> orders) {
    }

    /** 출고 대기 주문이 없음을 안내한다 */
    public void showNoConfirmedOrders() {
    }

    /**
     * 출고 처리 대상 선택값을 입력받는다.
     *
     * @param size 목록 크기
     * @return 선택 번호 (1-based)
     */
    public int inputReleaseChoice(int size) {
        return 1;
    }

    /** 출고 완료 메시지를 출력한다 */
    public void showReleased(Order order) {
    }

    /** 에러 메시지를 출력한다 */
    public void showError(String message) {
    }
}
