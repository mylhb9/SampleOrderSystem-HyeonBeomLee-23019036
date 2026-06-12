package com.ssemi.sampleorder.service;

import com.ssemi.sampleorder.exception.OrderNotFoundException;
import com.ssemi.sampleorder.exception.SampleNotFoundException;
import com.ssemi.sampleorder.model.*;
import com.ssemi.sampleorder.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 주문 도메인 비즈니스 로직 서비스.
 * 주문 접수·승인·거절·출고 전 과정을 담당하며,
 * 재고 충분/부족 분기에 따라 생산 큐 등록을 자동 처리한다.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    /** 생산 안전 계수: 실 생산량 계산 시 수율에 곱해지는 상수 */
    private static final double PRODUCTION_SAFETY_FACTOR = 0.9;

    private final OrderRepository orderRepository;
    private final SampleRepository sampleRepository;
    private final ProductionQueueRepository queueRepository;

    /**
     * 주문을 접수한다. 유효성 검증 후 RESERVED 상태로 저장한다.
     *
     * @param sampleId     주문 대상 시료 ID
     * @param customerName 고객 이름
     * @param quantity     주문 수량 (1 이상)
     * @return 생성된 주문 객체
     * @throws IllegalArgumentException 수량이 1 미만인 경우
     * @throws SampleNotFoundException  등록되지 않은 시료 ID인 경우
     */
    public Order place(String sampleId, String customerName, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("주문 수량은 1 이상이어야 합니다.");
        }
        if (!sampleRepository.existsById(sampleId)) {
            throw new SampleNotFoundException(sampleId);
        }
        int seq = orderRepository.nextSequence();
        String orderId = buildOrderId(seq);
        Order order = Order.builder()
                .orderId(orderId)
                .sampleId(sampleId)
                .customerName(customerName)
                .quantity(quantity)
                .status(OrderStatus.RESERVED)
                .createdAt(LocalDateTime.now())
                .build();
        orderRepository.save(order);
        return order;
    }

    /**
     * 주문을 승인한다.
     * 재고 >= 주문 수량이면 CONFIRMED로 전환하고 재고를 차감한다.
     * 재고 부족이면 PRODUCING으로 전환하고 생산 큐에 등록한다.
     *
     * @param orderId 승인할 주문 ID
     * @throws OrderNotFoundException  존재하지 않는 주문 ID인 경우
     * @throws SampleNotFoundException 시료 정보를 찾을 수 없는 경우
     */
    public void approve(String orderId) {
        Order order = findOrderOrThrow(orderId);
        Sample sample = sampleRepository.findById(order.getSampleId())
                .orElseThrow(() -> new SampleNotFoundException(order.getSampleId()));

        if (sample.getStock() >= order.getQuantity()) {
            // 재고 충분: CONFIRMED 전환 + 재고 차감
            sampleRepository.updateStock(order.getSampleId(), sample.getStock() - order.getQuantity());
            orderRepository.updateStatus(orderId, OrderStatus.CONFIRMED);
        } else {
            // 재고 부족: PRODUCING 전환 + 생산 큐 등록
            enqueueProduction(order, sample);
            orderRepository.updateStatus(orderId, OrderStatus.PRODUCING);
        }
    }

    /**
     * 주문을 거절한다. RESERVED → REJECTED 전환.
     *
     * @param orderId 거절할 주문 ID
     * @throws OrderNotFoundException 존재하지 않는 주문 ID인 경우
     */
    public void reject(String orderId) {
        findOrderOrThrow(orderId);
        orderRepository.updateStatus(orderId, OrderStatus.REJECTED);
    }

    /**
     * 주문을 출고 처리한다. CONFIRMED → RELEASE 전환.
     *
     * @param orderId 출고할 주문 ID
     * @throws OrderNotFoundException 존재하지 않는 주문 ID인 경우
     */
    public void release(String orderId) {
        findOrderOrThrow(orderId);
        orderRepository.updateStatus(orderId, OrderStatus.RELEASE);
    }

    /**
     * 특정 상태의 주문 목록을 반환한다.
     */
    public List<Order> findByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    /**
     * 전체 주문 목록을 반환한다.
     */
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    /**
     * 생산 큐에 항목을 등록한다.
     * 실 생산량 = ceil(부족수량 / (수율 * PRODUCTION_SAFETY_FACTOR))
     * 예상 생산 시간(분) = 평균 생산 시간 * 실 생산량
     */
    private void enqueueProduction(Order order, Sample sample) {
        int deficit = order.getQuantity() - sample.getStock();
        int actualProdQty = (int) Math.ceil(deficit / (sample.getYield() * PRODUCTION_SAFETY_FACTOR));
        double estimatedMinutes = sample.getAvgProdTime() * actualProdQty;
        queueRepository.enqueue(ProductionQueueItem.builder()
                .orderId(order.getOrderId())
                .sampleId(order.getSampleId())
                .deficitQty(deficit)
                .actualProdQty(actualProdQty)
                .estimatedMinutes(estimatedMinutes)
                .queuedAt(LocalDateTime.now())
                .build());
    }

    /**
     * 주문 ID로 조회하고 없으면 OrderNotFoundException을 던진다.
     */
    private Order findOrderOrThrow(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    /**
     * 주문 번호를 생성한다. 형식: ORD-yyyyMMdd-{4자리 시퀀스}
     */
    private String buildOrderId(int seq) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("ORD-%s-%04d", date, seq);
    }
}
