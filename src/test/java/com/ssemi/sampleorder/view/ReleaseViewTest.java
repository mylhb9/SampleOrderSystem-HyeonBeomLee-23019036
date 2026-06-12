package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import org.junit.jupiter.api.*;

import java.io.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ReleaseView 단위 테스트")
class ReleaseViewTest {

    private ReleaseView releaseView;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    private void initView(String input) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        releaseView = new ReleaseView(scanner);
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restore() {
        System.setOut(System.out);
    }

    private Order givenConfirmedOrder() {
        return Order.builder()
                .orderId("ORD-20260612-0001")
                .sampleId("S-001")
                .customerName("고객A")
                .quantity(30)
                .status(OrderStatus.CONFIRMED)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("showConfirmedOrders: 출고 가능 주문 목록이 출력된다")
    void showConfirmedOrders_printsTable() {
        initView("");
        releaseView.showConfirmedOrders(List.of(givenConfirmedOrder()));
        String output = outContent.toString();
        assertThat(output).contains("ORD-20260612-0001").contains("출고 가능");
    }

    @Test
    @DisplayName("showNoConfirmedOrders: 출고 대기 주문 없음 안내 메시지 출력")
    void showNoConfirmedOrders_printsMessage() {
        initView("");
        releaseView.showNoConfirmedOrders();
        assertThat(outContent.toString()).contains("없습니다");
    }

    @Test
    @DisplayName("inputReleaseChoice: 선택 번호를 파싱한다")
    void inputReleaseChoice_valid_returnsNumber() {
        initView("1\n");
        int result = releaseView.inputReleaseChoice(3);
        assertThat(result).isEqualTo(1);
    }

    @Test
    @DisplayName("showReleased: 출고 완료 메시지 출력")
    void showReleased_printsMessage() {
        initView("");
        releaseView.showReleased(givenConfirmedOrder());
        assertThat(outContent.toString()).contains("출고 처리 완료").contains("ORD-20260612-0001");
    }

    @Test
    @DisplayName("showError: 에러 메시지 출력")
    void showError_printsMessage() {
        initView("");
        releaseView.showError("출고 오류 발생");
        assertThat(outContent.toString()).contains("출고 오류 발생");
    }
}
