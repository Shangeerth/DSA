package xyz.hnd.dsa.app;

public class MenuRenderer {

    public static void printHeader(String title) {
        ConsoleUI.printHeader(title);
    }

    public static void printOption(int number, String text) {
        System.out.println(ConsoleUI.CYAN + number + ". " + ConsoleUI.RESET + text);
    }
}