package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.util.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * 출고 관련 콘솔 입출력 뷰.
 * CONFIRMED 상태 주문 목록 출력, 출고 대상 선택, 완료 안내를 담당한다.
 */
@Component
@RequiredArgsConstructor
public class ReleaseView {

    private final Scanner scanner;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * 출고 가능(CONFIRMED) 주문 목록을 번호 목록 형태로 출력한다.
     *
     * @param orders CONFIRMED 상태 주문 목록
     */
    public void showConfirmedOrders(List<Order> orders) {
        System.out.println(AnsiColors.BOLD_WHITE + "[ 출고 가능 주문 ]" + AnsiColors.RESET);
        System.out.printf("%-4s %-22s %-10s %-8s%n", "번호", "주문번호", "시료ID", "수량");
        System.out.println(AnsiColors.DARK_GRAY + "-".repeat(50) + AnsiColors.RESET);
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            System.out.printf("%-4d %-22s %-10s %-8d%n",
                i + 1, o.getOrderId(), o.getSampleId(), o.getQuantity());
        }
    }

    /**
     * 출고 대기 주문이 없음을 안내한다.
     */
    public void showNoConfirmedOrders() {
        System.out.println(AnsiColors.DARK_GRAY + "출고 가능한 주문이 없습니다." + AnsiColors.RESET);
    }

    /**
     * 출고 처리 대상 주문 번호를 입력받는다.
     *
     * @param size 목록 크기
     * @return 선택 번호 (1-based)
     */
    public int inputReleaseChoice(int size) {
        System.out.printf("출고할 주문 번호 (1~%d): ", size);
        return Integer.parseInt(scanner.nextLine().trim());
    }

    /**
     * 출고 완료 메시지를 출력한다.
     *
     * @param order 출고 처리된 주문 도메인 객체
     */
    public void showReleased(Order order) {
        System.out.println(AnsiColors.success(String.format(
            "출고 처리 완료 | 주문번호: %s | 수량: %d | 처리일시: %s | 상태: CONFIRMED → RELEASE",
            order.getOrderId(), order.getQuantity(), LocalDateTime.now().format(FMT))));
    }

    /**
     * 에러 메시지를 출력한다.
     *
     * @param message 출력할 에러 메시지
     */
    public void showError(String message) {
        System.out.println(AnsiColors.error(message));
    }
}
