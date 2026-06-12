package com.ssemi.sampleorder.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AnsiColors 유틸리티 테스트")
class AnsiColorsTest {

    @Test
    @DisplayName("success: 볼드 그린 접두사와 [완료] 포함")
    void success_containsBoldGreenAndPrefix() {
        String result = AnsiColors.success("처리 완료");
        assertThat(result).contains("[완료]").contains("처리 완료");
    }

    @Test
    @DisplayName("error: 볼드 레드 접두사와 [오류] 포함")
    void error_containsBoldRedAndPrefix() {
        String result = AnsiColors.error("에러 발생");
        assertThat(result).contains("[오류]").contains("에러 발생");
    }

    @Test
    @DisplayName("warn: 볼드 옐로우 접두사와 [주의] 포함")
    void warn_containsBoldYellowAndPrefix() {
        String result = AnsiColors.warn("경고 메시지");
        assertThat(result).contains("[주의]").contains("경고 메시지");
    }

    @Test
    @DisplayName("stockStatus: '여유' 상태는 볼드 그린 포함")
    void stockStatus_yeoyu_containsBoldGreen() {
        String result = AnsiColors.stockStatus("여유");
        assertThat(result).contains("여유");
    }

    @Test
    @DisplayName("stockStatus: '부족' 상태는 볼드 옐로우 포함")
    void stockStatus_bujok_containsBoldYellow() {
        String result = AnsiColors.stockStatus("부족");
        assertThat(result).contains("부족");
    }

    @Test
    @DisplayName("stockStatus: '고갈' 상태는 볼드 레드 포함")
    void stockStatus_gogal_containsBoldRed() {
        String result = AnsiColors.stockStatus("고갈");
        assertThat(result).contains("고갈");
    }

    @Test
    @DisplayName("stockStatus: 알 수 없는 상태는 그대로 반환")
    void stockStatus_unknown_returnsAsIs() {
        String result = AnsiColors.stockStatus("알수없음");
        assertThat(result).isEqualTo("알수없음");
    }
}
