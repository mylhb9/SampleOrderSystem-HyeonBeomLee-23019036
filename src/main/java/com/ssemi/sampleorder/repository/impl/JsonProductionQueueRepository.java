package com.ssemi.sampleorder.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssemi.sampleorder.model.ProductionQueueItem;
import com.ssemi.sampleorder.repository.ProductionQueueRepository;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * JSON 파일 기반 생산 큐 저장소 구현체.
 * queue.json에 생산 큐 항목을 저장하며 queuedAt 기준 FIFO를 보장한다.
 * synchronized 블록으로 동시성 안전성을 보장한다.
 */
@Repository
public class JsonProductionQueueRepository implements ProductionQueueRepository {

    private final ObjectMapper objectMapper;
    private final Path filePath;

    public JsonProductionQueueRepository(ObjectMapper objectMapper, Path dataDir) {
        this.objectMapper = objectMapper;
        this.filePath = dataDir.resolve("queue.json");
    }

    /** queue.json 파일에서 전체 생산 큐 항목을 읽어 반환한다 */
    private synchronized List<ProductionQueueItem> readAll() {
        try {
            if (!Files.exists(filePath)) return new ArrayList<>();
            return objectMapper.readValue(filePath.toFile(), new TypeReference<List<ProductionQueueItem>>() {});
        } catch (IOException e) {
            throw new RuntimeException("queue.json 읽기 실패", e);
        }
    }

    /** 생산 큐 항목 목록을 queue.json 파일에 덮어쓴다 */
    private synchronized void writeAll(List<ProductionQueueItem> items) {
        try {
            Files.createDirectories(filePath.getParent());
            objectMapper.writeValue(filePath.toFile(), items);
        } catch (IOException e) {
            throw new RuntimeException("queue.json 쓰기 실패", e);
        }
    }

    @Override
    public void enqueue(ProductionQueueItem item) {
        List<ProductionQueueItem> list = readAll();
        list.add(item);
        writeAll(list);
    }

    /** queuedAt 최솟값을 가진 항목을 반환한다. 큐가 비어있으면 Optional.empty() */
    @Override
    public Optional<ProductionQueueItem> peek() {
        return readAll().stream()
                .min(Comparator.comparing(ProductionQueueItem::getQueuedAt));
    }

    @Override
    public List<ProductionQueueItem> findAllOrderedByQueuedAt() {
        return readAll().stream()
                .sorted(Comparator.comparing(ProductionQueueItem::getQueuedAt))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteByOrderId(String orderId) {
        writeAll(readAll().stream()
                .filter(i -> !i.getOrderId().equals(orderId))
                .collect(Collectors.toList()));
    }

    @Override
    public int countAll() {
        return readAll().size();
    }
}
