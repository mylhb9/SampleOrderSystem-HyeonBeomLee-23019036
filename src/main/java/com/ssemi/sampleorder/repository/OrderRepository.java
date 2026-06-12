package com.ssemi.sampleorder.repository;

import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import java.util.List;
import java.util.Optional;

/**
 * 주문 저장소 인터페이스.
 * JSON 파일 기반 영속성 구현체와 테스트용 인메모리 구현체를 분리하기 위한 추상화.
 */
public interface OrderRepository {
    /** 주문을 저장한다 */
    void save(Order order);

    /** 주문 ID로 단건 조회한다 */
    Optional<Order> findById(String orderId);

    /** 전체 주문 목록을 생성일 오름차순으로 반환한다 */
    List<Order> findAll();

    /** 특정 상태의 주문 목록을 생성일 오름차순으로 반환한다 */
    List<Order> findByStatus(OrderStatus status);

    /** 주문 상태를 newStatus로 갱신한다 */
    void updateStatus(String orderId, OrderStatus newStatus);

    /** 전체 주문 수를 반환한다 */
    int countAll();

    /** 특정 상태의 주문 수를 반환한다 */
    int countByStatus(OrderStatus status);

    /**
     * 주문 번호 시퀀스를 1 증가시키고 증가된 값을 반환한다.
     * order_seq.txt 파일에 원자적으로 저장된다.
     */
    int nextSequence();
}
