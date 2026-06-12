package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.util.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * 메인 메뉴 콘솔 입출력 뷰.
 * 시스템 현황 헤더와 메인 메뉴를 출력하고 사용자 선택값을 읽는다.
 */
@Component
@RequiredArgsConstructor
public class MainView {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Scanner scanner;

    /**
     * 시스템 현황 헤더와 메인 메뉴를 출력한다.
     *
     * @param sampleCount 등록된 시료 종수
     * @param totalStock  전체 재고 합계
     * @param orderCount  전체 주문 건수
     * @param queueCount  생산 대기 건수
     */
    public void showHeader(int sampleCount, int totalStock, int orderCount, int queueCount) {
        String now = LocalDateTime.now().format(FORMATTER);
        String b = AnsiColors.CYAN + "║" + AnsiColors.RESET;
        System.out.println(AnsiColors.CYAN + "╔" + "═".repeat(62) + "╗" + AnsiColors.RESET);
        System.out.printf("%s  %s◈ S-SEMI%s  반도체 시료 생산주문관리 시스템  %s%s  %s%n",
                b, AnsiColors.BOLD_CYAN, AnsiColors.RESET, AnsiColors.DARK_GRAY, now, b);
        System.out.println(AnsiColors.CYAN + "╠══════════════╦═══════════════╦══════════════╦════════════════╣" + AnsiColors.RESET);
        System.out.printf("%s  시료 %s%3d종%s  %s  재고 %s%,7d%s  %s  주문 %s%3d건%s  %s  생산 %s%2d건 대기%s  %s%n",
                b, AnsiColors.BOLD_WHITE, sampleCount, AnsiColors.RESET,
                b, AnsiColors.BOLD_GREEN, totalStock, AnsiColors.RESET,
                b, AnsiColors.BOLD_WHITE, orderCount, AnsiColors.RESET,
                b, queueCount > 0 ? AnsiColors.BOLD_YELLOW : AnsiColors.BOLD_WHITE, queueCount, AnsiColors.RESET, b);
        System.out.println(AnsiColors.CYAN + "╠" + "═".repeat(62) + "╣" + AnsiColors.RESET);
        System.out.printf("%s  %s[1]%s 시료 관리          %s[2]%s 시료 주문%s%n",
                b, AnsiColors.BOLD_WHITE, AnsiColors.RESET, AnsiColors.BOLD_WHITE, AnsiColors.RESET, b);
        System.out.printf("%s  %s[3]%s 주문 승인/거절     %s[4]%s 모니터링%s%n",
                b, AnsiColors.BOLD_WHITE, AnsiColors.RESET, AnsiColors.BOLD_WHITE, AnsiColors.RESET, b);
        System.out.printf("%s  %s[5]%s 생산라인 조회      %s[6]%s 출고 처리    %s[0]%s 종료%s%n",
                b, AnsiColors.BOLD_WHITE, AnsiColors.RESET, AnsiColors.BOLD_WHITE, AnsiColors.RESET,
                AnsiColors.BOLD_WHITE, AnsiColors.RESET, b);
        System.out.println(AnsiColors.CYAN + "╚" + "═".repeat(62) + "╝" + AnsiColors.RESET);
        System.out.print("  " + AnsiColors.BOLD_CYAN + "▶ " + AnsiColors.RESET);
    }

    /**
     * 메인 메뉴 선택값을 입력받는다.
     * 숫자가 아닌 입력 또는 입력 스트림 종료 시 0(종료)을 반환한다.
     *
     * @return 선택한 메뉴 번호 (파싱 실패 또는 입력 없으면 0)
     */
    public int readMenuChoice() {
        try {
            if (!scanner.hasNextLine()) {
                return 0;
            }
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
