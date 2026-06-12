package com.ssemi.sampleorder.util;

public final class AnsiColors {

    private AnsiColors() {}

    public static final String RESET      = "\033[0m";
    public static final String BOLD       = "\033[1m";
    public static final String CYAN       = "\033[36m";
    public static final String GREEN      = "\033[32m";
    public static final String YELLOW     = "\033[33m";
    public static final String RED        = "\033[31m";
    public static final String DARK_GRAY  = "\033[90m";
    public static final String WHITE      = "\033[37m";

    public static final String BOLD_CYAN   = BOLD + CYAN;
    public static final String BOLD_GREEN  = BOLD + GREEN;
    public static final String BOLD_YELLOW = BOLD + YELLOW;
    public static final String BOLD_RED    = BOLD + RED;
    public static final String BOLD_WHITE  = BOLD + WHITE;

    public static String success(String msg) { return BOLD_GREEN  + "[완료] " + msg + RESET; }
    public static String error(String msg)   { return BOLD_RED    + "[오류] " + msg + RESET; }
    public static String warn(String msg)    { return BOLD_YELLOW + "[주의] " + msg + RESET; }

    public static String stockStatus(String status) {
        return switch (status) {
            case "여유" -> BOLD_GREEN  + "✓ 여유" + RESET;
            case "부족" -> BOLD_YELLOW + "△ 부족" + RESET;
            case "고갈" -> BOLD_RED    + "✕ 고갈" + RESET;
            default     -> status;
        };
    }
}
