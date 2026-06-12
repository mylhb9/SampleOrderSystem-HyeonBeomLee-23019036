package com.ssemi.sampleorder.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssemi.sampleorder.model.Order;
import com.ssemi.sampleorder.model.OrderStatus;
import com.ssemi.sampleorder.repository.OrderRepository;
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
 * JSON 파일 기반 주문 저장소 구현체.
 * orders.json에 주문 목록을, order_seq.txt에 주문 번호 시퀀스를 저장한다.
 * synchronized 블록으로 동시성 안전성을 보장한다.
 */
@Repository
public class JsonOrderRepository implements OrderRepository {

    private final ObjectMapper objectMapper;
    private final Path filePath;
    private final Path seqPath;

    public JsonOrderRepository(ObjectMapper objectMapper, Path dataDir) {
        this.objectMapper = objectMapper;
        this.filePath = dataDir.resolve("orders.json");
        this.seqPath = dataDir.resolve("order_seq.txt");
    }

    /** orders.json 파일에서 전체 주문 목록을 읽어 반환한다 */
    private synchronized List<Order> readAll() {
        try {
            if (!Files.exists(filePath)) return new ArrayList<>();
            return objectMapper.readValue(filePath.toFile(), new TypeReference<List<Order>>() {});
        } catch (IOException e) {
            throw new RuntimeException("orders.json 읽기 실패", e);
        }
    }

    /** 주문 목록을 orders.json 파일에 덮어쓴다 */
    private synchronized void writeAll(List<Order> orders) {
        try {
            Files.createDirectories(filePath.getParent());
            objectMapper.writeValue(filePath.toFile(), orders);
        } catch (IOException e) {
            throw new RuntimeException("orders.json 쓰기 실패", e);
        }
    }

    @Override
    public void save(Order order) {
        List<Order> list = readAll();
        list.add(order);
        writeAll(list);
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return readAll().stream()
                .filter(o -> o.getOrderId().equals(orderId))
                .findFirst();
    }

    @Override
    public List<Order> findAll() {
        List<Order> list = new ArrayList<>(readAll());
        list.sort(Comparator.comparing(Order::getCreatedAt));
        return list;
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return readAll().stream()
                .filter(o -> o.getStatus() == status)
                .sorted(Comparator.comparing(Order::getCreatedAt))
                .collect(Collectors.toList());
    }

    @Override
    public void updateStatus(String orderId, OrderStatus newStatus) {
        // 불변 모델이므로 Builder로 새 객체 생성 후 교체
        List<Order> list = readAll().stream()
                .map(o -> o.getOrderId().equals(orderId)
                        ? Order.builder()
                                .orderId(o.getOrderId())
                                .sampleId(o.getSampleId())
                                .customerName(o.getCustomerName())
                                .quantity(o.getQuantity())
                                .status(newStatus)
                                .createdAt(o.getCreatedAt())
                                .build()
                        : o)
                .collect(Collectors.toList());
        writeAll(list);
    }

    @Override
    public int countAll() {
        return readAll().size();
    }

    @Override
    public int countByStatus(OrderStatus status) {
        return (int) readAll().stream()
                .filter(o -> o.getStatus() == status)
                .count();
    }

    /**
     * order_seq.txt를 읽어 현재 시퀀스 값을 1 증가시키고 파일에 저장 후 반환한다.
     * 파일이 없으면 0부터 시작한다.
     */
    @Override
    public synchronized int nextSequence() {
        try {
            int current = Files.exists(seqPath)
                    ? Integer.parseInt(Files.readString(seqPath).trim()) : 0;
            int next = current + 1;
            Files.createDirectories(seqPath.getParent());
            Files.writeString(seqPath, String.valueOf(next));
            return next;
        } catch (IOException e) {
            throw new RuntimeException("order_seq.txt 읽기/쓰기 실패", e);
        }
    }
}
