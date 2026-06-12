package com.ssemi.sampleorder.util;

import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.repository.SampleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 애플리케이션 최초 실행 시 초기 시료 데이터를 적재하는 컴포넌트.
 * 이미 존재하는 시료 ID는 건너뛰어 중복 등록을 방지한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DummyDataInitializer implements ApplicationRunner {

    private final SampleRepository sampleRepository;

    /** 초기 적재할 시료 목록 */
    private static final List<Sample> INITIAL_SAMPLES = List.of(
        Sample.builder()
                .sampleId("S-001")
                .name("실리콘 웨이퍼-8인치")
                .avgProdTime(0.5)
                .yield(0.90)
                .stock(500)
                .build(),
        Sample.builder()
                .sampleId("S-002")
                .name("GaAs 기판-3인치")
                .avgProdTime(1.2)
                .yield(0.85)
                .stock(200)
                .build(),
        Sample.builder()
                .sampleId("S-003")
                .name("SiC 에피웨이퍼")
                .avgProdTime(2.0)
                .yield(0.75)
                .stock(100)
                .build()
    );

    /**
     * 애플리케이션 시작 직후 초기 시료 데이터를 적재한다.
     * 이미 존재하는 시료 ID는 건너뛰어 멱등성을 보장한다.
     *
     * @param args 애플리케이션 인수 (미사용)
     */
    @Override
    public void run(ApplicationArguments args) {
        INITIAL_SAMPLES.forEach(sample -> {
            if (!sampleRepository.existsById(sample.getSampleId())) {
                sampleRepository.save(sample);
                log.info("초기 시료 등록: {}", sample.getSampleId());
            }
        });
    }
}
