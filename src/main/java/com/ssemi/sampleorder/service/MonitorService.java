package com.ssemi.sampleorder.service;

import com.ssemi.sampleorder.model.*;
import com.ssemi.sampleorder.repository.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 주문 및 재고 현황 모니터링 서비스.
 * 상태별 주문 건수 집계와 시료별 재고 상태 분류를 제공한다.
 */
@Service
@RequiredArgsConstructor
public class MonitorService {

    private final OrderRepository orderRepository;
    private final SampleRepository sampleRepository;

    /**
     * 상태별 주문 건수를 집계하여 반환한다.
     * REJECTED 상태는 집계에서 제외한다.
     *
     * @return OrderStatus → 건수 맵 (RESERVED, CONFIRMED, PRODUCING, RELEASE)
     */
    public Map<OrderStatus, Integer> getOrderStats() {
        Map<OrderStatus, Integer> stats = new LinkedHashMap<>();
        stats.put(OrderStatus.RESERVED,  orderRepository.countByStatus(OrderStatus.RESERVED));
        stats.put(OrderStatus.CONFIRMED,  orderRepository.countByStatus(OrderStatus.CONFIRMED));
        stats.put(OrderStatus.PRODUCING, orderRepository.countByStatus(OrderStatus.PRODUCING));
        stats.put(OrderStatus.RELEASE,   orderRepository.countByStatus(OrderStatus.RELEASE));
        return stats;
    }

    /**
     * 전체 시료의 재고 상태 목록을 반환한다.
     * 재고 상태 분류 기준:
     *   - 고갈: 재고 == 0
     *   - 부족: 재고 > 0 && 재고 < 대기 주문 수량 합산
     *   - 여유: 재고 >= 대기 주문 수량 합산
     * 대기 주문: RESERVED + CONFIRMED + PRODUCING 상태 주문
     */
    public List<StockStatusDto> getStockStatuses() {
        // RESERVED, CONFIRMED, PRODUCING 주문을 대기 주문으로 간주
        List<Order> pending = new ArrayList<>();
        pending.addAll(orderRepository.findByStatus(OrderStatus.RESERVED));
        pending.addAll(orderRepository.findByStatus(OrderStatus.CONFIRMED));
        pending.addAll(orderRepository.findByStatus(OrderStatus.PRODUCING));

        return sampleRepository.findAll().stream()
                .map(sample -> {
                    int pendingQty = pending.stream()
                            .filter(o -> o.getSampleId().equals(sample.getSampleId()))
                            .mapToInt(Order::getQuantity)
                            .sum();
                    String status;
                    if (sample.getStock() == 0) {
                        status = "고갈";
                    } else if (sample.getStock() < pendingQty) {
                        status = "부족";
                    } else {
                        status = "여유";
                    }
                    return new StockStatusDto(
                            sample.getSampleId(), sample.getName(),
                            sample.getStock(), pendingQty, status);
                })
                .collect(Collectors.toList());
    }

    /**
     * 시료별 재고 현황 DTO.
     */
    @Getter
    public static class StockStatusDto {
        /** 시료 ID */
        private final String sampleId;
        /** 시료 이름 */
        private final String name;
        /** 현재 재고 */
        private final int stock;
        /** 대기 주문 수량 합산 */
        private final int pendingQty;
        /** 재고 상태 (고갈 / 부족 / 여유) */
        private final String status;

        public StockStatusDto(String sampleId, String name, int stock, int pendingQty, String status) {
            this.sampleId = sampleId;
            this.name = name;
            this.stock = stock;
            this.pendingQty = pendingQty;
            this.status = status;
        }
    }
}
