package com.ssemi.sampleorder.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.repository.impl.JsonSampleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JsonSampleRepository 단위 테스트")
class JsonSampleRepositoryTest {

    @TempDir
    Path tempDir;

    JsonSampleRepository repo;

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        repo = new JsonSampleRepository(mapper, tempDir);
    }

    /** 테스트용 시료 객체 생성 헬퍼 */
    private Sample givenSample(String id) {
        return Sample.builder().sampleId(id).name("테스트시료-" + id)
                .avgProdTime(0.5).yield(0.9).stock(100).build();
    }

    @Test
    @DisplayName("시료를 저장하고 ID로 조회한다")
    void save_andFindById_success() {
        // given
        repo.save(givenSample("S-001"));

        // when
        Optional<Sample> found = repo.findById("S-001");

        // then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("테스트시료-S-001");
    }

    @Test
    @DisplayName("이름 키워드로 부분 검색한다")
    void findByNameContaining_keyword_matchingList() {
        // given
        repo.save(givenSample("S-001"));
        repo.save(givenSample("S-002"));

        // when
        List<Sample> results = repo.findByNameContaining("S-001");

        // then
        assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("재고를 업데이트한다")
    void updateStock_updatesCorrectly() {
        // given
        repo.save(givenSample("S-001"));

        // when
        repo.updateStock("S-001", 50);

        // then
        assertThat(repo.findById("S-001").get().getStock()).isEqualTo(50);
    }

    @Test
    @DisplayName("존재하지 않는 ID 조회 시 Optional.empty 반환")
    void findById_notExists_empty() {
        // when & then
        assertThat(repo.findById("S-NOT-EXIST")).isEmpty();
    }

    @Test
    @DisplayName("existsById: 존재하면 true, 없으면 false")
    void existsById_trueAndFalse() {
        // given
        repo.save(givenSample("S-001"));

        // then
        assertThat(repo.existsById("S-001")).isTrue();
        assertThat(repo.existsById("S-NOT-EXIST")).isFalse();
    }

    @Test
    @DisplayName("sumAllStock은 전체 재고 합을 반환한다")
    void sumAllStock_returnsSum() {
        // given
        repo.save(givenSample("S-001")); // stock=100
        repo.save(givenSample("S-002")); // stock=100

        // when & then
        assertThat(repo.sumAllStock()).isEqualTo(200);
    }

    @Test
    @DisplayName("findAll은 sampleId 오름차순으로 정렬된 목록을 반환한다")
    void findAll_sortedBySampleId() {
        // given
        repo.save(givenSample("S-002"));
        repo.save(givenSample("S-001"));

        // when
        var all = repo.findAll();

        // then
        assertThat(all).hasSize(2);
        assertThat(all.get(0).getSampleId()).isEqualTo("S-001");
        assertThat(all.get(1).getSampleId()).isEqualTo("S-002");
    }

    @Test
    @DisplayName("countAll은 전체 시료 수를 반환한다")
    void countAll_returnsTotal() {
        // given
        repo.save(givenSample("S-001"));
        repo.save(givenSample("S-002"));

        // when & then
        assertThat(repo.countAll()).isEqualTo(2);
    }
}
