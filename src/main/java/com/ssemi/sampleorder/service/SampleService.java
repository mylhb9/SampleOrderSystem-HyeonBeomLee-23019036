package com.ssemi.sampleorder.service;

import com.ssemi.sampleorder.exception.DuplicateSampleIdException;
import com.ssemi.sampleorder.exception.SampleNotFoundException;
import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.repository.SampleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 시료 도메인 비즈니스 로직 서비스.
 * 시료 등록, 조회, 검색을 담당하며 수율 검증과 중복 ID 방어를 수행한다.
 */
@Service
@RequiredArgsConstructor
public class SampleService {

    private final SampleRepository sampleRepository;

    /**
     * 새로운 시료를 등록한다.
     * 수율 유효성 및 ID 중복 여부를 검증한 뒤 저장소에 저장한다.
     *
     * @param sample 등록할 시료 객체
     * @throws IllegalArgumentException       수율이 0.0 이하이거나 1.0 초과인 경우
     * @throws DuplicateSampleIdException     이미 등록된 시료 ID인 경우
     */
    public void register(Sample sample) {
        validateYield(sample.getYield());
        if (sampleRepository.existsById(sample.getSampleId())) {
            throw new DuplicateSampleIdException(sample.getSampleId());
        }
        sampleRepository.save(sample);
    }

    /**
     * 전체 시료 목록을 반환한다.
     */
    public List<Sample> findAll() {
        return sampleRepository.findAll();
    }

    /**
     * 시료 ID로 단건 조회한다.
     *
     * @param sampleId 조회할 시료 ID
     * @return 해당 시료
     * @throws SampleNotFoundException 존재하지 않는 시료 ID인 경우
     */
    public Sample findById(String sampleId) {
        return sampleRepository.findById(sampleId)
                .orElseThrow(() -> new SampleNotFoundException(sampleId));
    }

    /**
     * 이름에 keyword가 포함된 시료 목록을 반환한다.
     *
     * @param keyword 검색 키워드
     */
    public List<Sample> search(String keyword) {
        return sampleRepository.findByNameContaining(keyword);
    }

    /**
     * 수율 유효성을 검증한다. 0.0 초과 1.0 이하만 허용한다.
     */
    private void validateYield(double yield) {
        if (yield <= 0.0 || yield > 1.0) {
            throw new IllegalArgumentException("수율은 0.0 초과 1.0 이하여야 합니다. 입력값: " + yield);
        }
    }
}
