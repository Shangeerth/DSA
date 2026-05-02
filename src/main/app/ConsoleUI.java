package xyz.hnd.dsa.app;

import java.util.Scanner;

public class ConsoleUI {

    private static final Scanner sc = new Scanner(System.in);

    // ANSI Color Codes
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String CYAN = "\u001B[36m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String RED = "\u001B[31m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";

    public static String readLine(String prompt) {
        System.out.print(CYAN + prompt + RESET);
        return sc.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(CYAN + prompt + RESET);
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println(RED + "[ERROR] Please enter a valid number." + RESET);
            }
        }
    }

    public static void pause() {
        System.out.println(YELLOW + "\nPress Enter to continue..." + RESET);
        sc.nextLine();
    }

    public static void printSuccess(String msg) {
        System.out.println(GREEN + "[SUCCESS] " + msg + RESET);
    }

    public static void printInfo(String msg) {
        System.out.println(CYAN + "[INFO] " + msg + RESET);
    }

    public static void printWarning(String msg) {
        System.out.println(YELLOW + "[WARNING] " + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println(RED + "[ERROR] " + msg + RESET);
    }

    public static void printHeader(String title) {
        System.out.println("\n" + BLUE + BOLD + "=".repeat(50) + RESET);
        System.out.println(BLUE + BOLD + "  " + title.toUpperCase() + RESET);
        System.out.println(BLUE + BOLD + "=".repeat(50) + RESET);
    }

    public static void printSeparator() {
        System.out.println(PURPLE + "-".repeat(60) + RESET);
    }
}