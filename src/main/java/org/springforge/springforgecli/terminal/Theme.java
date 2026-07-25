package org.springforge.springforgecli.terminal;

public final class Theme {


    private Theme() {}

    // Raw ANSI codes
    public static final String RESET   = "\u001B[0m";
    public static final String BOLD    = "\u001B[1m";
    public static final String DIM     = "\u001B[2m";
    public static final String CYAN    = "\u001B[36m";
    public static final String GREEN   = "\u001B[32m";
    public static final String RED     = "\u001B[31m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String GRAY    = "\u001B[90m";
    public static final String WHITE   = "\u001B[97m";

    // Symbols
    public static final String POINTER      = ">";
    public static final String CHECK        = "</>";
    public static final String CROSS        = "x";
    public static final String CHECKBOX_ON  = "[" + GREEN + "x" + RESET + "]";
    public static final String CHECKBOX_OFF = "[ ]";

    public static String divider(int width) {
        return GRAY + "-".repeat(Math.max(1, width - 2)) + RESET;
    }

    public static String title(String emoji, String text) {
        return BOLD + emoji + " " + text + RESET;
    }

    public static String label(String text) {
        return BOLD + WHITE + text + RESET;
    }

    public static String muted(String text) {
        return GRAY + text + RESET;
    }

    public static String pointerLine(String text) {
        return CYAN + POINTER + RESET + " " + BOLD + text + RESET;
    }

    public static String plainLine(String text) {
        return "  " + text;
    }

    public static String success(String text) {
        return GREEN + CHECK + RESET + " " + text;
    }

    public static String error(String text) {
        return RED + CROSS + RESET + " " + text;
    }
}
