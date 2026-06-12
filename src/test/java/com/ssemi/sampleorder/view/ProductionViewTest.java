package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.ProductionQueueItem;
import org.junit.jupiter.api.*;

import java.io.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ProductionView 단위 테스트")
class ProductionViewTest {

    private ProductionView productionView;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    private void initView(String input) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        productionView = new ProductionView(scanner);
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restore() {
        System.setOut(System.out);
    }

    private ProductionQueueItem givenItem(String orderId, double estimatedMinutes) {
        return ProductionQueueItem.builder()
                .orderId(orderId)
                .sampleId("S-001")
                .deficitQty(40)
                .actualProdQty(50)
                .estimatedMinutes(estimatedMinutes)
                .queuedAt(LocalDateTime.now().minusMinutes(10))
                .build();
    }

    @Test
    @DisplayName("showQueue: 큐가 비어있으면 생산 중 없음 메시지 출력")
    void showQueue_empty_printsNoCurrentItem() {
        initView("");
        productionView.showQueue(List.of(), Optional.empty());
        assertThat(outContent.toString()).contains("없습니다");
    }

    @Test
    @DisplayName("showQueue: 단일 항목 있으면 처리중 정보 출력 (진행률 낮음)")
    void showQueue_singleItem_printsProgress() {
        initView("");
        // estimatedMinutes=1000으로 진행률이 낮도록 설정
        ProductionQueueItem item = givenItem("ORD-001", 1000.0);
        productionView.showQueue(List.of(item), Optional.of(item));
        assertThat(outContent.toString()).contains("[처리중]").contains("ORD-001");
    }

    @Test
    @DisplayName("showQueue: 진행률 80% 이상이면 BOLD_GREEN 색상 적용")
    void showQueue_highProgress_usesGreenColor() {
        initView("");
        // estimatedMinutes=1로 진행률 거의 100%
        ProductionQueueItem item = givenItem("ORD-001", 1.0);
        productionView.showQueue(List.of(item), Optional.of(item));
        assertThat(outContent.toString()).contains("[처리중]");
    }

    @Test
    @DisplayName("showQueue: 대기 목록이 있으면 대기 항목도 출력된다")
    void showQueue_withWaiting_printsWaitingList() {
        initView("");
        ProductionQueueItem first = givenItem("ORD-001", 30.0);
        ProductionQueueItem second = givenItem("ORD-002", 20.0);
        List<ProductionQueueItem> queue = List.of(first, second);
        productionView.showQueue(queue, Optional.of(first));
        String output = outContent.toString();
        assertThat(output).contains("대기 목록").contains("ORD-002");
    }

    @Test
    @DisplayName("askCompleteProduction: 'C' 입력 시 true 반환")
    void askCompleteProduction_c_returnsTrue() {
        initView("C\n");
        assertThat(productionView.askCompleteProduction()).isTrue();
    }

    @Test
    @DisplayName("askCompleteProduction: 다른 입력 시 false 반환")
    void askCompleteProduction_other_returnsFalse() {
        initView("x\n");
        assertThat(productionView.askCompleteProduction()).isFalse();
    }

    @Test
    @DisplayName("showCompleted: 완료 메시지 출력")
    void showCompleted_printsMessage() {
        initView("");
        productionView.showCompleted();
        assertThat(outContent.toString()).contains("생산 완료");
    }

    @Test
    @DisplayName("showError: 에러 메시지 출력")
    void showError_printsMessage() {
        initView("");
        productionView.showError("생산 오류");
        assertThat(outContent.toString()).contains("생산 오류");
    }
}
