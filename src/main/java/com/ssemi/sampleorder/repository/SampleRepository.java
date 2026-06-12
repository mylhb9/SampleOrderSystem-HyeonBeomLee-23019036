package com.ssemi.sampleorder.repository;

import com.ssemi.sampleorder.model.Sample;
import java.util.List;
import java.util.Optional;

/**
 * 시료 저장소 인터페이스.
 * JSON 파일 기반 영속성 구현체와 테스트용 인메모리 구현체를 분리하기 위한 추상화.
 */
public interface SampleRepository {
    /** 시료를 저장한다 */
    void save(Sample sample);

    /** 시료 ID로 단건 조회한다 */
    Optional<Sample> findById(String sampleId);

    /** 전체 시료 목록을 조회한다 */
    List<Sample> findAll();

    /** 이름에 keyword가 포함된 시료 목록을 조회한다 */
    List<Sample> findByNameContaining(String keyword);

    /** 시료의 재고를 newStock으로 갱신한다 */
    void updateStock(String sampleId, int newStock);

    /** 시료 ID 존재 여부를 반환한다 */
    boolean existsById(String sampleId);

    /** 전체 시료 수를 반환한다 */
    int countAll();

    /** 전체 재고 합계를 반환한다 */
    int sumAllStock();
}
