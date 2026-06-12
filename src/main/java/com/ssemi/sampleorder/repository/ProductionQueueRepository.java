package com.ssemi.sampleorder.repository;

import com.ssemi.sampleorder.model.ProductionQueueItem;
import java.util.List;
import java.util.Optional;

/**
 * 생산 큐 저장소 인터페이스.
 * FIFO 방식으로 항목을 관리하며, queuedAt 기준으로 정렬된 목록을 반환한다.
 */
public interface ProductionQueueRepository {
    /** 생산 큐에 항목을 등록한다 */
    void enqueue(ProductionQueueItem item);

    /** 가장 먼저 등록된 항목(queuedAt 최소값)을 제거 없이 반환한다 */
    Optional<ProductionQueueItem> peek();

    /** 전체 큐 항목을 queuedAt 오름차순으로 반환한다 */
    List<ProductionQueueItem> findAllOrderedByQueuedAt();

    /** 특정 주문 ID에 해당하는 큐 항목을 제거한다 */
    void deleteByOrderId(String orderId);

    /** 현재 큐에 등록된 항목 수를 반환한다 */
    int countAll();
}
