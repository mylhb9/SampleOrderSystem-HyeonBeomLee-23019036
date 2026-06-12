package com.ssemi.sampleorder.util;

import com.ssemi.sampleorder.repository.SampleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.DefaultApplicationArguments;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@DisplayName("DummyDataInitializer 단위 테스트")
class DummyDataInitializerTest {

    @Mock
    private SampleRepository sampleRepository;

    @InjectMocks
    private DummyDataInitializer dummyDataInitializer;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("초기 시료가 없으면 모두 저장한다 (3건)")
    void run_noExistingSamples_savesAll() throws Exception {
        // given: 모든 시료가 미존재
        given(sampleRepository.existsById(any())).willReturn(false);

        // when
        dummyDataInitializer.run(new DefaultApplicationArguments());

        // then: 3개 시료 모두 저장
        then(sampleRepository).should(times(3)).save(any());
    }

    @Test
    @DisplayName("이미 등록된 시료는 건너뛴다")
    void run_existingSamples_skipsExisting() throws Exception {
        // given: S-001은 이미 존재, S-002와 S-003은 없음
        given(sampleRepository.existsById("S-001")).willReturn(true);
        given(sampleRepository.existsById("S-002")).willReturn(false);
        given(sampleRepository.existsById("S-003")).willReturn(false);

        // when
        dummyDataInitializer.run(new DefaultApplicationArguments());

        // then: S-001은 저장 안 하고 S-002, S-003만 저장 (2건)
        then(sampleRepository).should(times(2)).save(any());
    }
}
