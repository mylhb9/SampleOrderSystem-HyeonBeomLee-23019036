package com.ssemi.sampleorder.service;

import com.ssemi.sampleorder.model.*;
import com.ssemi.sampleorder.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 생산 큐 도메인 비즈니스 로직 서비스.
 * 생산 완료 처리 시 큐 제거, 재고 업데이트, 주문 상태 전환을 일괄 수행한다.
 */
@Service
@RequiredArgsConstructor
public class ProductionService {

    private final ProductionQueueRepository queueRepository;
    private final OrderRepository orderRepository;
    private final SampleRepository sampleRepository;

    /**
     * 생산 큐의 최선두 항목을 생산 완료 처리한다.
     * 처리 순서: 재고 업데이트 → 큐 항목 제거 → 주문 CONFIRMED 전환
     * 새 재고 = 기존 재고 + 실 생산량 - 주문 수량
     * 큐가 비어있으면 아무 작업도 하지 않는다.
     */
    public void completeCurrentProduction() {
        queueRepository.peek().ifPresent(item -> {
            Sample sample = sampleRepository.findById(item.getSampleId()).orElseThrow();
            Order order = orderRepository.findById(item.getOrderId()).orElseThrow();

            // 새 재고 = 기존 재고 + 실 생산량 - 주문 수량
            int newStock = sample.getStock() + item.getActualProdQty() - order.getQuantity();
            sampleRepository.updateStock(item.getSampleId(), newStock);
            queueRepository.deleteByOrderId(item.getOrderId());
            orderRepository.updateStatus(item.getOrderId(), OrderStatus.CONFIRMED);
        });
    }

    /**
     * 전체 생산 큐를 queuedAt 오름차순(FIFO)으로 반환한다.
     */
    public List<ProductionQueueItem> getQueue() {
        return queueRepository.findAllOrderedByQueuedAt();
    }

    /**
     * 현재 생산 중인 최선두 큐 항목을 반환한다.
     * 큐가 비어있으면 {@code Optional.empty()}를 반환한다.
     */
    public Optional<ProductionQueueItem> getCurrentItem() {
        return queueRepository.peek();
    }
}
