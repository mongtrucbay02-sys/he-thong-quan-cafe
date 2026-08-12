package util;

import java.util.Scanner;

public class ConsoleHelper {
    private static final Scanner sc = new Scanner(System.in);

    public static final String RESET   = "\u001B[0m";
    public static final String RED     = "\u001B[31m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String CYAN    = "\u001B[36m";
    public static final String BOLD    = "\u001B[1m";

    public static String readLine(String prompt) {
        System.out.print(CYAN + prompt + RESET);
        return sc.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            try { System.out.print(CYAN + prompt + RESET);
                return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { printError("Nhập số nguyên hợp lệ!"); }
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            try { System.out.print(CYAN + prompt + RESET);
                return Double.parseDouble(sc.nextLine().trim().replace(",", "")); }
            catch (NumberFormatException e) { printError("Nhập số hợp lệ!"); }
        }
    }

    public static boolean confirm(String msg) {
        return readLine(msg + " (y/n): ").equalsIgnoreCase("y");
    }

    public static void printSuccess(String m) { System.out.println(GREEN  + " ✔ " + m + RESET); }
    public static void printError(String m)   { System.out.println(RED    + " ✘ " + m + RESET); }
    public static void printWarning(String m) { System.out.println(YELLOW + " ⚠ " + m + RESET); }
    public static void printInfo(String m)    { System.out.println(BLUE   + " ℹ " + m + RESET); }

    public static void printHeader(String title) {
        System.out.println(BOLD + YELLOW + "\n" + "═".repeat(66));
        System.out.printf(BOLD + YELLOW + "  ☕  %-60s%n", title);
        System.out.println("═".repeat(66) + RESET);
    }

    public static void printSubHeader(String t) {
        System.out.println("\n" + BOLD + CYAN + "  ▶ " + t + RESET);
        System.out.println(YELLOW + "  " + "─".repeat(60) + RESET);
    }

    public static void printSeparator() {
        System.out.println(YELLOW + "  " + "─".repeat(64) + RESET);
    }

    public static void pressEnter() {
        System.out.print(YELLOW + "\n  [ Nhấn Enter để tiếp tục... ]" + RESET);
        sc.nextLine();
    }

    public static void clearScreen() {
        System.out.print("\033[H\033[2J"); System.out.flush();
    }

    // Menu box helpers
    public static void boxTop()     { System.out.println(YELLOW + "  ┌" + "─".repeat(54) + "┐" + RESET); }
    public static void boxBottom()  { System.out.println(YELLOW + "  └" + "─".repeat(54) + "┘" + RESET); }
    public static void boxDivider() { System.out.println(YELLOW + "  ├" + "─".repeat(54) + "┤" + RESET); }

    public static void boxItem(int n, String label) {
        System.out.printf(YELLOW + "  │" + RESET + "  %-2d. %-49s" + YELLOW + "│" + RESET + "%n", n, label);
    }

    public static void boxTitle(String title) {
        System.out.printf(YELLOW + "  │" + BOLD + "  %-52s" + RESET + YELLOW + "│" + RESET + "%n", title);
    }
}
