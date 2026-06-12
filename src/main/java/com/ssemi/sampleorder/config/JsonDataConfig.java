package com.ssemi.sampleorder.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;

/**
 * JSON 파일 기반 데이터 영속성 설정
 * - ObjectMapper: JavaTimeModule 등록, 날짜를 ISO-8601 문자열로 직렬화
 * - dataDir: app.data.dir 프로퍼티로 지정된 디렉터리, 없으면 자동 생성
 */
@Configuration
public class JsonDataConfig {

    /**
     * ObjectMapper 빈 생성
     * JavaTimeModule 등록으로 LocalDateTime 등 Java 시간 타입 직렬화 지원
     * WRITE_DATES_AS_TIMESTAMPS 비활성화로 ISO-8601 문자열 포맷 사용
     */
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /**
     * 데이터 디렉터리 경로 빈 생성
     * 디렉터리가 없으면 자동으로 생성한다
     *
     * @param dir application.properties의 app.data.dir 값
     * @return 데이터 디렉터리 Path
     * @throws IOException 디렉터리 생성 실패 시
     */
    @Bean
    public Path dataDir(@Value("${app.data.dir}") String dir) throws IOException {
        Path path = Path.of(dir);
        Files.createDirectories(path);
        return path;
    }

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
