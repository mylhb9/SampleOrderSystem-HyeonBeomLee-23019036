package com.ssemi.sampleorder.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.repository.SampleRepository;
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
 * JSON 파일 기반 시료 저장소 구현체.
 * samples.json 파일을 read-modify-write 방식으로 갱신하며,
 * synchronized 블록으로 동시성 안전성을 보장한다.
 */
@Repository
public class JsonSampleRepository implements SampleRepository {

    private final ObjectMapper objectMapper;
    private final Path filePath;

    public JsonSampleRepository(ObjectMapper objectMapper, Path dataDir) {
        this.objectMapper = objectMapper;
        this.filePath = dataDir.resolve("samples.json");
    }

    /** samples.json 파일에서 전체 시료 목록을 읽어 반환한다 */
    private synchronized List<Sample> readAll() {
        try {
            if (!Files.exists(filePath)) return new ArrayList<>();
            return objectMapper.readValue(filePath.toFile(), new TypeReference<List<Sample>>() {});
        } catch (IOException e) {
            throw new RuntimeException("samples.json 읽기 실패", e);
        }
    }

    /** 시료 목록을 samples.json 파일에 덮어쓴다 */
    private synchronized void writeAll(List<Sample> samples) {
        try {
            Files.createDirectories(filePath.getParent());
            objectMapper.writeValue(filePath.toFile(), samples);
        } catch (IOException e) {
            throw new RuntimeException("samples.json 쓰기 실패", e);
        }
    }

    @Override
    public void save(Sample sample) {
        List<Sample> list = readAll();
        list.add(sample);
        writeAll(list);
    }

    @Override
    public Optional<Sample> findById(String sampleId) {
        return readAll().stream()
                .filter(s -> s.getSampleId().equals(sampleId))
                .findFirst();
    }

    @Override
    public List<Sample> findAll() {
        List<Sample> list = new ArrayList<>(readAll());
        list.sort(Comparator.comparing(Sample::getSampleId));
        return list;
    }

    @Override
    public List<Sample> findByNameContaining(String keyword) {
        return readAll().stream()
                .filter(s -> s.getName().contains(keyword))
                .sorted(Comparator.comparing(Sample::getSampleId))
                .collect(Collectors.toList());
    }

    @Override
    public void updateStock(String sampleId, int newStock) {
        // 불변 모델이므로 Builder로 새 객체 생성 후 교체
        List<Sample> list = readAll().stream()
                .map(s -> s.getSampleId().equals(sampleId)
                        ? Sample.builder()
                                .sampleId(s.getSampleId())
                                .name(s.getName())
                                .avgProdTime(s.getAvgProdTime())
                                .yield(s.getYield())
                                .stock(newStock)
                                .build()
                        : s)
                .collect(Collectors.toList());
        writeAll(list);
    }

    @Override
    public boolean existsById(String sampleId) {
        return readAll().stream().anyMatch(s -> s.getSampleId().equals(sampleId));
    }

    @Override
    public int countAll() {
        return readAll().size();
    }

    @Override
    public int sumAllStock() {
        return readAll().stream().mapToInt(Sample::getStock).sum();
    }
}
