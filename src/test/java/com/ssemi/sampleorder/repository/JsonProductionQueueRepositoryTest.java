package com.ssemi.sampleorder.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ssemi.sampleorder.model.ProductionQueueItem;
import com.ssemi.sampleorder.repository.impl.JsonProductionQueueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JsonProductionQueueRepository 단위 테스트")
class JsonProductionQueueRepositoryTest {

    @TempDir
    Path tempDir;

    JsonProductionQueueRepository repo;

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        repo = new JsonProductionQueueRepository(mapper, tempDir);
    }

    /** 테스트용 생산 큐 항목 생성 헬퍼 */
    private ProductionQueueItem givenItem(String orderId, LocalDateTime queuedAt) {
        return ProductionQueueItem.builder()
                .orderId(orderId).sampleId("S-001")
                .deficitQty(40).actualProdQty(50)
                .estimatedMinutes(50.0).queuedAt(queuedAt).build();
    }

    @Test
    @DisplayName("큐 등록 후 FIFO 조회")
    void enqueue_andFindAll_fifo() {
        // given
        repo.enqueue(givenItem("ORD-001", LocalDateTime.now().minusMinutes(10)));
        repo.enqueue(givenItem("ORD-002", LocalDateTime.now()));

        // when
        List<ProductionQueueItem> queue = repo.findAllOrderedByQueuedAt();

        // then
        assertThat(queue).hasSize(2);
        assertThat(queue.get(0).getOrderId()).isEqualTo("ORD-001");
    }

    @Test
    @DisplayName("peek은 가장 먼저 등록된 항목을 반환한다")
    void peek_returnEarliest() {
        // given
        repo.enqueue(givenItem("ORD-001", LocalDateTime.now().minusMinutes(5)));
        repo.enqueue(givenItem("ORD-002", LocalDateTime.now()));

        // when & then
        assertThat(repo.peek().get().getOrderId()).isEqualTo("ORD-001");
    }

    @Test
    @DisplayName("deleteByOrderId로 항목을 제거한다")
    void deleteByOrderId_removes() {
        // given
        repo.enqueue(givenItem("ORD-001", LocalDateTime.now()));

        // when
        repo.deleteByOrderId("ORD-001");

        // then
        assertThat(repo.countAll()).isZero();
    }

    @Test
    @DisplayName("큐가 비어있으면 peek은 Optional.empty를 반환한다")
    void peek_emptyQueue_returnsEmpty() {
        // when & then
        assertThat(repo.peek()).isEmpty();
    }
}
