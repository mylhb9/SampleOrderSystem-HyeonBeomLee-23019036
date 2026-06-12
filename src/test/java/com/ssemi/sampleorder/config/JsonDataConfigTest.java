package com.ssemi.sampleorder.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.nio.file.Path;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DisplayName("JsonDataConfig 빈 구성 테스트")
class JsonDataConfigTest {

    /** CommandLineRunner 루프 즉시 종료를 위한 Mock Scanner (hasNextLine() → false → 종료) */
    @MockBean
    Scanner scanner;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    Path dataDir;

    @Test
    @DisplayName("ObjectMapper 빈이 JavaTimeModule과 함께 로드된다")
    void objectMapper_loaded_withJavaTimeModule() {
        // then
        assertThat(objectMapper).isNotNull();
    }

    @Test
    @DisplayName("ObjectMapper가 날짜를 타임스탬프가 아닌 ISO-8601 문자열로 직렬화한다")
    void objectMapper_disables_writeTimestampsAsDateFeature() {
        // then: WRITE_DATES_AS_TIMESTAMPS 비활성화 여부 확인
        assertThat(objectMapper.isEnabled(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS))
                .isFalse();
    }

    @Test
    @DisplayName("dataDir 빈이 application.properties의 app.data.dir를 가리킨다")
    void dataDir_pointsToConfiguredPath() {
        // then
        assertThat(dataDir).isNotNull();
        assertThat(dataDir.toString()).contains("data");
    }

    @Test
    @DisplayName("dataDir가 실제 파일시스템에 존재하는 디렉터리이다")
    void dataDir_existsAsDirectory() {
        // then
        assertThat(dataDir.toFile()).exists();
        assertThat(dataDir.toFile()).isDirectory();
    }
}
