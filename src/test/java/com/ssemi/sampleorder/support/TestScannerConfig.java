package com.ssemi.sampleorder.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.io.ByteArrayInputStream;
import java.util.Scanner;

/**
 * 통합 테스트용 Scanner 설정.
 * Application.run()의 CommandLineRunner 루프가 즉시 종료되도록
 * 빈 입력 스트림을 가진 Scanner 빈을 제공한다.
 * MainView.readMenuChoice()는 hasNextLine()이 false면 0(종료)을 반환하므로
 * 루프가 즉시 종료된다.
 */
@TestConfiguration
public class TestScannerConfig {

    /**
     * 테스트 환경에서 즉시 종료되는 Scanner 빈을 제공한다.
     * 빈 입력 스트림 → hasNextLine()이 false → readMenuChoice()가 0 반환 → 루프 종료.
     */
    @Bean
    @Primary
    public Scanner scanner() {
        return new Scanner(new ByteArrayInputStream(new byte[0]));
    }
}
