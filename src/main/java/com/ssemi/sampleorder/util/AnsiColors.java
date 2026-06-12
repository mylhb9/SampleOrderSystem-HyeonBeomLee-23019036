package com.ssemi.sampleorder.util;

public final class AnsiColors {

    private AnsiColors() {}

    public static final String RESET       = "\033[0m";
    public static final String BOLD        = "\033[1m";
    public static final String CYAN        = "\033[36m";
    public static final String GREEN       = "\033[32m";
    public static final String YELLOW      = "\033[33m";
    public static final String RED         = "\033[31m";
    public static final String DARK_GRAY   = "\033[90m";
    public static final String WHITE       = "\033[37m";
    public static final String BOLD_CYAN   = "\033[1;36m";
    public static final String BOLD_WHITE  = "\033[1;37m";
    public static final String BOLD_GREEN  = "\033[1;32m";
    public static final String BOLD_YELLOW = "\033[1;33m";
    public static final String BOLD_RED    = "\033[1;31m";

    public static String success(String msg) {
        return BOLD_GREEN + "[완료] " + msg + RESET;
    }

    public static String error(String msg) {
        return BOLD_RED + "[오류] " + msg + RESET;
    }

    public static String warn(String msg) {
        return BOLD_YELLOW + "[주의] " + msg + RESET;
    }

    public static String stockStatus(String status) {
        return switch (status) {
            case "여유" -> BOLD_GREEN + status + RESET;
            case "부족" -> BOLD_YELLOW + status + RESET;
            case "고갈" -> BOLD_RED + status + RESET;
            default -> status;
        };
    }

    /** ANSI 이스케이프 코드를 제거한 순수 문자열 반환 */
    public static String stripAnsi(String s) {
        return s.replaceAll("\033\\[[;\\d]*m", "");
    }

    /** 한글·CJK 등 2컬럼 문자를 고려한 터미널 출력 폭 계산 */
    public static int terminalWidth(String s) {
        int width = 0;
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            width += isWideChar(cp) ? 2 : 1;
            i += Character.charCount(cp);
        }
        return width;
    }

    private static boolean isWideChar(int cp) {
        return (cp >= 0xAC00 && cp <= 0xD7AF)   // 한글 음절
            || (cp >= 0x1100 && cp <= 0x11FF)   // 한글 자모
            || (cp >= 0x3130 && cp <= 0x318F)   // 한글 호환 자모
            || (cp >= 0x4E00 && cp <= 0x9FFF)   // CJK 통합 한자
            || (cp >= 0xFF01 && cp <= 0xFF60);  // 전각 문자
    }

}
