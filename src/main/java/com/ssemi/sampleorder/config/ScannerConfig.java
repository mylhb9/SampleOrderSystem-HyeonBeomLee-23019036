package com.ssemi.sampleorder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Scanner;

/**
 * 콘솔 입력 Scanner 빈 설정
 * System.in을 공유 Scanner로 등록하여 싱글턴으로 관리
 */
@Configuration
public class ScannerConfig {

    /**
     * Scanner 빈 생성
     * 콘솔(System.in)로부터 사용자 입력을 읽는다
     */
    @Bean
    public Scanner scanner() {
        return new Scanner(System.in);
    }
}
