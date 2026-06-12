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

    // 한글 2컬럼 폭을 반영한 프레임 내부 너비 (터미널 컬럼 기준)
    private static final int INNER_WIDTH = 66;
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
        String c = AnsiColors.CYAN;
        String r = AnsiColors.RESET;

        System.out.println(c + "╔" + "═".repeat(INNER_WIDTH) + "╗" + r);
        System.out.println(row(
                "  " + AnsiColors.BOLD_CYAN + "◈ S-SEMI" + r
                + "   반도체 시료 생산주문관리 시스템   "
                + AnsiColors.DARK_GRAY + now + r + "   "));
        System.out.println(c + "╠" + "═".repeat(14) + "╦" + "═".repeat(16)
                + "╦" + "═".repeat(14) + "╦" + "═".repeat(19) + "╣" + r);
        System.out.println(row(statsRow(sampleCount, totalStock, orderCount, queueCount)));
        System.out.println(c + "╠" + "═".repeat(INNER_WIDTH) + "╣" + r);
        System.out.println(row(menuItem("[1]") + " 시료 관리          " + menuItem("[2]") + " 시료 주문"));
        System.out.println(row(menuItem("[3]") + " 주문 승인/거절     " + menuItem("[4]") + " 모니터링"));
        System.out.println(row(menuItem("[5]") + " 생산라인 조회      " + menuItem("[6]") + " 출고 처리    " + menuItem("[0]") + " 종료"));
        System.out.println(c + "╚" + "═".repeat(INNER_WIDTH) + "╝" + r);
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

    /** ANSI 코드를 포함한 content를 INNER_WIDTH 폭에 맞춰 패딩 후 ║ 테두리로 감싼다. */
    private String row(String content) {
        int visWidth = AnsiColors.terminalWidth(AnsiColors.stripAnsi(content));
        int pad = Math.max(0, INNER_WIDTH - visWidth);
        return AnsiColors.CYAN + "║" + AnsiColors.RESET
                + content
                + " ".repeat(pad)
                + AnsiColors.CYAN + "║" + AnsiColors.RESET;
    }

    /** 4열 통계 행 내부 콘텐츠 조립 (각 열 너비: 14, 16, 14, 19 터미널 컬럼) */
    private String statsRow(int sampleCount, int totalStock, int orderCount, int queueCount) {
        String sep   = AnsiColors.CYAN + "║" + AnsiColors.RESET;
        String c1    = String.format("  시료 %s%3d종%s  ", AnsiColors.BOLD_WHITE,  sampleCount, AnsiColors.RESET);
        String c2    = String.format("  재고 %s%,7d%s  ", AnsiColors.BOLD_GREEN,   totalStock,  AnsiColors.RESET);
        String c3    = String.format("  주문 %s%3d건%s  ", AnsiColors.BOLD_WHITE,  orderCount,  AnsiColors.RESET);
        String qClr  = queueCount > 0 ? AnsiColors.BOLD_YELLOW : AnsiColors.BOLD_WHITE;
        String c4    = String.format("  생산 %s%2d건 대기%s   ", qClr,             queueCount,  AnsiColors.RESET);
        return c1 + sep + c2 + sep + c3 + sep + c4;
    }

    private String menuItem(String key) {
        return "  " + AnsiColors.BOLD_WHITE + key + AnsiColors.RESET;
    }
}
