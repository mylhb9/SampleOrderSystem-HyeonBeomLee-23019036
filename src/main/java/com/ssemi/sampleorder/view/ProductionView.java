package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.ProductionQueueItem;
import com.ssemi.sampleorder.util.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * 생산라인 관련 콘솔 입출력 뷰.
 * 생산 큐 현황 출력, 완료 처리 입력, 결과 안내를 담당한다.
 */
@Component
@RequiredArgsConstructor
public class ProductionView {

    private final Scanner scanner;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    /**
     * 생산 큐 현황을 출력한다.
     * 현재 처리 중인 항목의 진행률과 대기 목록의 예상 완료 시각을 표시한다.
     *
     * @param queue   전체 생산 큐 목록
     * @param current 현재 최선두(처리 중) 항목
     */
    public void showQueue(List<ProductionQueueItem> queue, Optional<ProductionQueueItem> current) {
        System.out.println(AnsiColors.BOLD_WHITE + "[ 생산라인 현황 ]" + AnsiColors.RESET);
        if (current.isEmpty()) {
            System.out.println(AnsiColors.DARK_GRAY + "현재 생산 중인 항목이 없습니다." + AnsiColors.RESET);
            return;
        }
        ProductionQueueItem item = current.get();
        double progress = calcProgress(item);
        System.out.printf("  [처리중] %s | 시료: %s | 생산량: %d | 진행률: %s%.1f%%%s%n",
            item.getOrderId(), item.getSampleId(), item.getActualProdQty(),
            progress >= 80 ? AnsiColors.BOLD_GREEN : AnsiColors.BOLD_YELLOW,
            progress, AnsiColors.RESET);

        if (queue.size() > 1) {
            System.out.println(AnsiColors.BOLD_WHITE + "  [ 대기 목록 ]" + AnsiColors.RESET);
            for (int i = 1; i < queue.size(); i++) {
                ProductionQueueItem w = queue.get(i);
                LocalDateTime eta = calcEta(queue, i);
                System.out.printf("  [%d] %s | 시료: %s | 생산량: %d | 예상완료: %s%n",
                    i, w.getOrderId(), w.getSampleId(), w.getActualProdQty(), eta.format(FMT));
            }
        }
    }

    /**
     * 생산 완료 처리 여부를 입력받는다.
     * 'C' 입력 시 true, 그 외 입력 시 false를 반환한다.
     *
     * @return 완료 처리 여부 (C 입력 시 true)
     */
    public boolean askCompleteProduction() {
        System.out.print(AnsiColors.BOLD_CYAN + "  [C] 완료 처리 / 다른 키 입력 시 취소 > " + AnsiColors.RESET);
        return "C".equalsIgnoreCase(scanner.nextLine().trim());
    }

    /**
     * 생산 완료 처리 완료 메시지를 출력한다.
     */
    public void showCompleted() {
        System.out.println(AnsiColors.success("생산 완료 처리 — 주문 상태가 CONFIRMED로 변경되었습니다."));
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
     * 현재 항목의 진행률을 계산한다 (최대 99.9%).
     *
     * @param item 처리 중인 생산 큐 항목
     * @return 진행률 (0.0 ~ 99.9)
     */
    private double calcProgress(ProductionQueueItem item) {
        long elapsed = Duration.between(item.getQueuedAt(), LocalDateTime.now()).toMinutes();
        return Math.min((elapsed / item.getEstimatedMinutes()) * 100.0, 99.9);
    }

    /**
     * 대기 항목의 예상 완료 시각을 계산한다.
     * 0번 항목 시작 시각 기준으로 index까지의 누적 생산 시간을 더한다.
     *
     * @param queue 전체 큐 목록
     * @param index 대기 목록 내 인덱스
     * @return 예상 완료 시각
     */
    private LocalDateTime calcEta(List<ProductionQueueItem> queue, int index) {
        double cumulative = queue.subList(0, index + 1)
                .stream().mapToDouble(ProductionQueueItem::getEstimatedMinutes).sum();
        return queue.get(0).getQueuedAt().plusMinutes((long) cumulative);
    }
}
