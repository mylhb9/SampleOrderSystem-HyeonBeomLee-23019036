package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import org.junit.jupiter.api.*;

import java.io.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OrderView 단위 테스트")
class OrderViewTest {

    private OrderView orderView;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    private void initView(String input) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        orderView = new OrderView(scanner);
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restore() {
        System.setOut(System.out);
    }

    private Order givenOrder(OrderStatus status) {
        return Order.builder()
                .orderId("ORD-20260612-0001")
                .sampleId("S-001")
                .customerName("고객A")
                .quantity(30)
                .status(status)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("inputOrderInfo: 시료ID, 고객명, 수량을 순서대로 파싱한다")
    void inputOrderInfo_valid_returnsParsed() {
        initView("S-001\n고객A\n30\n");
        String[] result = orderView.inputOrderInfo();
        assertThat(result[0]).isEqualTo("S-001");
        assertThat(result[1]).isEqualTo("고객A");
        assertThat(result[2]).isEqualTo("30");
    }

    @Test
    @DisplayName("showOrderCreated: 주문 완료 메시지가 출력된다")
    void showOrderCreated_printsMessage() {
        initView("");
        orderView.showOrderCreated(givenOrder(OrderStatus.RESERVED));
        assertThat(outContent.toString()).contains("ORD-20260612-0001").contains("30");
    }

    @Test
    @DisplayName("showReservedOrders: 주문 목록 헤더와 내용이 출력된다")
    void showReservedOrders_printsTable() {
        initView("");
        orderView.showReservedOrders(List.of(givenOrder(OrderStatus.RESERVED)));
        String output = outContent.toString();
        assertThat(output).contains("ORD-20260612-0001").contains("S-001");
    }

    @Test
    @DisplayName("showNoReservedOrders: 대기 주문 없음 안내 메시지 출력")
    void showNoReservedOrders_printsMessage() {
        initView("");
        orderView.showNoReservedOrders();
        assertThat(outContent.toString()).contains("없습니다");
    }

    @Test
    @DisplayName("inputApproveOrRejectChoice: 선택번호와 처리구분을 파싱한다")
    void inputApproveOrRejectChoice_valid_returnsParsed() {
        initView("1\n2\n");
        int[] result = orderView.inputApproveOrRejectChoice(3);
        assertThat(result[0]).isEqualTo(1);
        assertThat(result[1]).isEqualTo(2);
    }

    @Test
    @DisplayName("showApproved: 승인 완료 메시지 출력")
    void showApproved_printsMessage() {
        initView("");
        orderView.showApproved("ORD-20260612-0001");
        assertThat(outContent.toString()).contains("승인 완료");
    }

    @Test
    @DisplayName("showRejected: 거절 완료 메시지 출력")
    void showRejected_printsMessage() {
        initView("");
        orderView.showRejected("ORD-20260612-0001");
        assertThat(outContent.toString()).contains("거절");
    }

    @Test
    @DisplayName("showError: 에러 메시지 출력")
    void showError_printsMessage() {
        initView("");
        orderView.showError("테스트 오류");
        assertThat(outContent.toString()).contains("테스트 오류");
    }
}
