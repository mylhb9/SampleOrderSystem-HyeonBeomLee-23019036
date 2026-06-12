package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.ProductionQueueItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * 생산 관련 콘솔 입출력 뷰 스텁.
 * 실제 구현 전까지 기본값을 반환한다.
 */
@Component
@RequiredArgsConstructor
public class ProductionView {

    private final Scanner scanner;

    /**
     * 생산 큐 및 현재 처리 중인 항목을 출력한다.
     *
     * @param queue   전체 생산 큐
     * @param current 현재 최선두 항목
     */
    public void showQueue(List<ProductionQueueItem> queue, Optional<ProductionQueueItem> current) {
    }

    /** 생산 완료 처리 여부를 입력받는다 */
    public boolean askCompleteProduction() {
        return false;
    }

    /** 생산 완료 메시지를 출력한다 */
    public void showCompleted() {
    }

    /** 에러 메시지를 출력한다 */
    public void showError(String message) {
    }
}
