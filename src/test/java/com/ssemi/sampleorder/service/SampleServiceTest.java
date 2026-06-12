package com.ssemi.sampleorder.service;

import com.ssemi.sampleorder.exception.DuplicateSampleIdException;
import com.ssemi.sampleorder.exception.SampleNotFoundException;
import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.repository.SampleRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@DisplayName("SampleService 단위 테스트")
class SampleServiceTest {

    @Mock private SampleRepository sampleRepository;
    @InjectMocks private SampleService sampleService;

    @BeforeEach
    void setUp() { MockitoAnnotations.openMocks(this); }

    private Sample givenSample(String id, double yield) {
        return Sample.builder().sampleId(id).name("테스트시료")
                .avgProdTime(0.5).yield(yield).stock(0).build();
    }

    @Nested @DisplayName("시료 등록")
    class Register {

        @Test @DisplayName("새로운 시료를 정상 등록한다")
        void register_newSample_callsSave() {
            given(sampleRepository.existsById("S-001")).willReturn(false);
            Sample sample = givenSample("S-001", 0.9);
            sampleService.register(sample);
            then(sampleRepository).should().save(sample);
        }

        @Test @DisplayName("중복 ID 등록 시 DuplicateSampleIdException 발생")
        void register_duplicateId_throws() {
            given(sampleRepository.existsById("S-001")).willReturn(true);
            assertThatThrownBy(() -> sampleService.register(givenSample("S-001", 0.9)))
                    .isInstanceOf(DuplicateSampleIdException.class);
        }

        @Test @DisplayName("수율 0.0 이하이면 IllegalArgumentException 발생")
        void register_yieldZero_throws() {
            assertThatThrownBy(() -> sampleService.register(givenSample("S-002", 0.0)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("수율");
        }

        @Test @DisplayName("수율 1.0 초과이면 IllegalArgumentException 발생")
        void register_yieldOverOne_throws() {
            assertThatThrownBy(() -> sampleService.register(givenSample("S-003", 1.1)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("수율");
        }
    }

    @Nested @DisplayName("시료 조회/검색")
    class FindAndSearch {

        @Test @DisplayName("존재하지 않는 ID 조회 시 SampleNotFoundException 발생")
        void findById_notExists_throws() {
            given(sampleRepository.findById("S-999")).willReturn(Optional.empty());
            assertThatThrownBy(() -> sampleService.findById("S-999"))
                    .isInstanceOf(SampleNotFoundException.class);
        }

        @Test @DisplayName("키워드 검색 결과를 반환한다")
        void search_keyword_returnsMatching() {
            given(sampleRepository.findByNameContaining("웨이퍼"))
                    .willReturn(List.of(givenSample("S-001", 0.9)));
            assertThat(sampleService.search("웨이퍼")).hasSize(1);
        }

        @Test @DisplayName("findAll은 전체 시료 목록을 반환한다")
        void findAll_returnsList() {
            given(sampleRepository.findAll())
                    .willReturn(List.of(givenSample("S-001", 0.9), givenSample("S-002", 0.8)));
            assertThat(sampleService.findAll()).hasSize(2);
        }

        @Test @DisplayName("findById: 존재하는 ID 조회 시 해당 시료 반환")
        void findById_exists_returnsSample() {
            given(sampleRepository.findById("S-001"))
                    .willReturn(java.util.Optional.of(givenSample("S-001", 0.9)));
            assertThat(sampleService.findById("S-001").getSampleId()).isEqualTo("S-001");
        }
    }
}
