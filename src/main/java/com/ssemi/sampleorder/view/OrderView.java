package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.util.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * 주문 관련 콘솔 입출력 뷰.
 * 주문 접수, 승인/거절, 결과 출력 기능의 사용자 인터페이스를 담당한다.
 */
@Component
@RequiredArgsConstructor
public class OrderView {

    private final Scanner scanner;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * 주문 정보(시료 ID, 고객명, 수량)를 순서대로 입력받는다.
     *
     * @return String[]{시료ID, 고객명, 수량 문자열}
     */
    public String[] inputOrderInfo() {
        System.out.print("시료 ID: ");
        String sampleId = scanner.nextLine().trim();
        System.out.print("고객명: ");
        String customer = scanner.nextLine().trim();
        System.out.print("주문 수량: ");
        String qty = scanner.nextLine().trim();
        return new String[]{sampleId, customer, qty};
    }

    /**
     * 주문 생성 완료 메시지를 출력한다.
     *
     * @param order 생성된 주문 도메인 객체
     */
    public void showOrderCreated(Order order) {
        System.out.println(AnsiColors.success(String.format(
            "주문 접수 완료 | %s | 수량: %d | 상태: %s",
            order.getOrderId(), order.getQuantity(), order.getStatus())));
    }

    /**
     * 승인/거절 대기(RESERVED) 주문 목록을 번호 목록 형태로 출력한다.
     *
     * @param orders RESERVED 상태 주문 목록
     */
    public void showReservedOrders(List<Order> orders) {
        System.out.println(AnsiColors.BOLD_WHITE + "[ 승인/거절 대기 주문 ]" + AnsiColors.RESET);
        System.out.printf("%-4s %-22s %-10s %-8s %-12s%n", "번호", "주문번호", "시료ID", "수량", "접수일시");
        System.out.println(AnsiColors.DARK_GRAY + "-".repeat(60) + AnsiColors.RESET);
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            System.out.printf("%-4d %-22s %-10s %-8d %-12s%n",
                i + 1, o.getOrderId(), o.getSampleId(), o.getQuantity(),
                o.getCreatedAt().format(FMT));
        }
    }

    /**
     * 승인/거절 대기 주문이 없음을 안내한다.
     */
    public void showNoReservedOrders() {
        System.out.println(AnsiColors.DARK_GRAY + "승인/거절 대기 중인 주문이 없습니다." + AnsiColors.RESET);
    }

    /**
     * 승인/거절 대상 주문 번호와 처리 구분을 입력받는다.
     *
     * @param size 목록 크기
     * @return int[]{선택번호(1-based), 처리구분(1=승인, 2=거절)}
     */
    public int[] inputApproveOrRejectChoice(int size) {
        System.out.printf("선택할 주문 번호 (1~%d): ", size);
        int idx = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("[1] 승인  [2] 거절 > ");
        int action = Integer.parseInt(scanner.nextLine().trim());
        return new int[]{idx, action};
    }

    /**
     * 주문 승인 완료 메시지를 출력한다.
     *
     * @param orderId 승인된 주문 번호
     */
    public void showApproved(String orderId) {
        System.out.println(AnsiColors.success(orderId + " 승인 완료"));
    }

    /**
     * 주문 거절 완료 메시지를 출력한다.
     *
     * @param orderId 거절된 주문 번호
     */
    public void showRejected(String orderId) {
        System.out.println(AnsiColors.warn(orderId + " 거절 처리 완료"));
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
