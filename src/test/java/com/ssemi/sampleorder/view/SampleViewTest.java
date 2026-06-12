package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.Sample;
import org.junit.jupiter.api.*;

import java.io.*;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SampleView 단위 테스트")
class SampleViewTest {

    private SampleView sampleView;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    private void initView(String input) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        sampleView = new SampleView(scanner);
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restore() { System.setOut(System.out); }

    @Test
    @DisplayName("시료 등록 입력: ID, 이름, 생산시간, 수율을 순서대로 파싱한다")
    void inputSample_valid_returnsSample() {
        initView("S-001\n실리콘 웨이퍼\n0.5\n0.9\n");
        Sample result = sampleView.inputSample();
        assertThat(result.getSampleId()).isEqualTo("S-001");
        assertThat(result.getName()).isEqualTo("실리콘 웨이퍼");
        assertThat(result.getAvgProdTime()).isEqualTo(0.5);
        assertThat(result.getYield()).isEqualTo(0.9);
        assertThat(result.getStock()).isZero();
    }

    @Test
    @DisplayName("시료 목록 출력 시 테이블 헤더와 시료 정보가 포함된다")
    void showSampleList_containsHeaderAndData() {
        initView("");
        sampleView.showSampleList(List.of(
            Sample.builder().sampleId("S-001").name("웨이퍼")
                    .avgProdTime(0.5).yield(0.9).stock(100).build()
        ));
        String output = outContent.toString();
        assertThat(output).contains("S-001").contains("웨이퍼").contains("100");
    }

    @Test
    @DisplayName("검색 결과 없으면 검색 결과 없음 출력")
    void showSearchResult_emptyList_printsNoResult() {
        initView("");
        sampleView.showSearchResult(List.of());
        assertThat(outContent.toString()).contains("검색 결과 없음");
    }

    @Test
    @DisplayName("시료 목록 10건 이하이면 페이지네이션 없이 전체 출력")
    void showSampleList_tenOrFewer_noPagination() {
        initView("");
        List<Sample> samples = IntStream.rangeClosed(1, 10)
                .mapToObj(i -> Sample.builder().sampleId("S-" + i).name("시료" + i)
                        .avgProdTime(0.5).yield(0.9).stock(100).build())
                .collect(Collectors.toList());
        sampleView.showSampleList(samples);
        assertThat(outContent.toString()).doesNotContain("[N] 다음페이지");
    }

    @Test
    @DisplayName("시료 목록 11건 이상이면 첫 페이지 10건만 출력하고 [N] 다음페이지 표시")
    void showSampleList_moreThanTen_showsPagination() {
        initView("N\n");
        List<Sample> samples = IntStream.rangeClosed(1, 11)
                .mapToObj(i -> Sample.builder().sampleId("S-" + i).name("시료" + i)
                        .avgProdTime(0.5).yield(0.9).stock(100).build())
                .collect(Collectors.toList());
        sampleView.showSampleList(samples);
        assertThat(outContent.toString()).contains("[N] 다음페이지");
    }
}
