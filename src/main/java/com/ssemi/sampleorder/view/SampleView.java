package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.util.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

/**
 * 시료 관련 콘솔 입출력 뷰.
 * 시료 등록, 목록 조회, 검색 기능의 사용자 인터페이스를 담당한다.
 */
@Component
@RequiredArgsConstructor
public class SampleView {

    private final Scanner scanner;
    /** 페이지당 표시 건수 */
    private static final int PAGE_SIZE = 10;

    /**
     * 시료 등록 정보를 입력받아 Sample 객체를 반환한다.
     *
     * @return 입력값으로 구성된 Sample (재고는 0으로 초기화)
     */
    public Sample inputSample() {
        System.out.print("시료 ID: ");
        String sampleId = scanner.nextLine().trim();
        System.out.print("시료 이름: ");
        String name = scanner.nextLine().trim();
        System.out.print("평균 생산시간 (분/ea): ");
        double avgProdTime = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("수율 (0.0 초과 ~ 1.0): ");
        double yield = Double.parseDouble(scanner.nextLine().trim());
        return Sample.builder()
                .sampleId(sampleId).name(name)
                .avgProdTime(avgProdTime).yield(yield).stock(0)
                .build();
    }

    /**
     * 검색 키워드를 입력받는다.
     *
     * @return 입력된 검색 키워드 (공백 제거)
     */
    public String inputSearchKeyword() {
        System.out.print("검색 키워드: ");
        return scanner.nextLine().trim();
    }

    /**
     * 시료 관리 서브 메뉴 선택값을 입력받는다.
     * 숫자가 아닌 입력 또는 입력 스트림 종료 시 -1을 반환한다.
     *
     * @return 선택한 메뉴 번호 (파싱 실패 시 -1)
     */
    public int readSubMenuChoice() {
        System.out.println(AnsiColors.BOLD_WHITE + "[ 시료 관리 ]" + AnsiColors.RESET);
        System.out.println("  [1] 시료 등록   [2] 목록 조회   [3] 검색");
        System.out.print(AnsiColors.BOLD_CYAN + "  ▶ " + AnsiColors.RESET);
        try {
            if (!scanner.hasNextLine()) {
                return -1;
            }
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * 시료 목록을 페이지네이션(PAGE_SIZE=10)으로 출력한다.
     * 11건 이상이면 [N] 다음페이지 입력 프롬프트를 표시한다.
     *
     * @param samples 출력할 시료 목록
     */
    public void showSampleList(List<Sample> samples) {
        if (samples.isEmpty()) {
            System.out.println("등록된 시료가 없습니다.");
            return;
        }
        int page = 0;
        while (true) {
            int from = page * PAGE_SIZE;
            int to = Math.min(from + PAGE_SIZE, samples.size());
            printSampleTable(samples.subList(from, to));
            if (to >= samples.size()) break;
            System.out.print("[N] 다음페이지 / 다른 키 입력 시 종료 > ");
            String input = scanner.nextLine().trim();
            if (!"N".equalsIgnoreCase(input)) break;
            page++;
        }
    }

    /**
     * 시료 테이블을 포맷에 맞춰 출력한다.
     *
     * @param samples 출력할 시료 부분 목록
     */
    private void printSampleTable(List<Sample> samples) {
        System.out.printf("%-12s %-25s %-14s %-8s %-8s%n",
                "시료ID", "이름", "생산시간(분/ea)", "수율", "재고");
        System.out.println(AnsiColors.DARK_GRAY + "-".repeat(70) + AnsiColors.RESET);
        for (Sample s : samples) {
            System.out.printf("%-12s %-25s %-14.1f %-8.2f %-8d%n",
                    s.getSampleId(), s.getName(),
                    s.getAvgProdTime(), s.getYield(), s.getStock());
        }
    }

    /**
     * 시료 등록 성공 메시지를 출력한다.
     *
     * @param sample 등록 완료된 시료
     */
    public void showRegisterSuccess(Sample sample) {
        System.out.println(AnsiColors.success(
            String.format("%s — %s 등록 완료", sample.getSampleId(), sample.getName())));
    }

    /**
     * 검색 결과를 출력한다.
     * 결과가 없으면 안내 메시지를 출력한다.
     *
     * @param results 검색 결과 목록
     */
    public void showSearchResult(List<Sample> results) {
        if (results.isEmpty()) {
            System.out.println(AnsiColors.DARK_GRAY + "검색 결과 없음" + AnsiColors.RESET);
            return;
        }
        showSampleList(results);
    }

    /**
     * 에러 메시지를 출력한다.
     *
     * @param message 출력할 에러 메시지
     */
    public void showError(String message) {
        System.out.println(AnsiColors.error(message));
    }
}
