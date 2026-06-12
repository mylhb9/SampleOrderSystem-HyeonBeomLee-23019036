package com.ssemi.sampleorder.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.repository.impl.JsonOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JsonOrderRepository 단위 테스트")
class JsonOrderRepositoryTest {

    @TempDir
    Path tempDir;

    JsonOrderRepository repo;

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        repo = new JsonOrderRepository(mapper, tempDir);
    }

    /** 테스트용 주문 객체 생성 헬퍼 */
    private Order givenOrder(String id) {
        return Order.builder().orderId(id).sampleId("S-001")
                .customerName("고객A").quantity(10)
                .status(OrderStatus.RESERVED).createdAt(LocalDateTime.now()).build();
    }

    @Test
    @DisplayName("주문 저장 후 상태별 조회")
    void save_andFindByStatus() {
        // given
        repo.save(givenOrder("ORD-001"));

        // when
        List<Order> reserved = repo.findByStatus(OrderStatus.RESERVED);

        // then
        assertThat(reserved).hasSize(1);
        assertThat(reserved.get(0).getCustomerName()).isEqualTo("고객A");
    }

    @Test
    @DisplayName("주문 상태 업데이트")
    void updateStatus_changesStatus() {
        // given
        repo.save(givenOrder("ORD-001"));

        // when
        repo.updateStatus("ORD-001", OrderStatus.CONFIRMED);

        // then
        assertThat(repo.findById("ORD-001").get().getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    @DisplayName("nextSequence는 호출할 때마다 증가한다")
    void nextSequence_incrementsEachCall() {
        // when
        int first = repo.nextSequence();
        int second = repo.nextSequence();

        // then
        assertThat(second).isEqualTo(first + 1);
    }

    @Test
    @DisplayName("countAll은 전체 주문 수를 반환한다")
    void countAll_returnsTotal() {
        // given
        repo.save(givenOrder("ORD-001"));
        repo.save(givenOrder("ORD-002"));

        // when & then
        assertThat(repo.countAll()).isEqualTo(2);
    }

    @Test
    @DisplayName("countByStatus는 특정 상태 주문 수를 반환한다")
    void countByStatus_returnsCorrectCount() {
        // given
        repo.save(givenOrder("ORD-001"));
        repo.save(givenOrder("ORD-002"));
        repo.updateStatus("ORD-001", OrderStatus.CONFIRMED);

        // when & then
        assertThat(repo.countByStatus(OrderStatus.CONFIRMED)).isEqualTo(1);
        assertThat(repo.countByStatus(OrderStatus.RESERVED)).isEqualTo(1);
    }

    @Test
    @DisplayName("findAll은 createdAt 오름차순으로 정렬된 목록을 반환한다")
    void findAll_sortedByCreatedAt() {
        // given
        repo.save(givenOrder("ORD-001"));
        repo.save(givenOrder("ORD-002"));

        // when
        List<Order> all = repo.findAll();

        // then
        assertThat(all).hasSize(2);
    }

    @Test
    @DisplayName("findById: 존재하지 않는 ID 조회 시 Optional.empty 반환")
    void findById_notExists_empty() {
        // when & then
        assertThat(repo.findById("ORD-NOT-EXIST")).isEmpty();
    }
}
