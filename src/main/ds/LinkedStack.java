package ds;

import java.time.format.DateTimeFormatter;

import app.ConsoleUI;
import model.Booking;

public class LinkedStack<T> {

    private static class Node<E> {
        E data;
        Node<E> next;

        Node(E data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node<T> top;
    private int size;
    private final int capacity;

    public LinkedStack(int capacity) {
        this.capacity = capacity;
        this.top = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public boolean isFull() {
        return size >= capacity;
    }

    public void push(T value) {
        if (isFull()) {
            ConsoleUI.printError("Stack is full. Cannot push element.");
            return;
        }
        Node<T> newNode = new Node<>(value);
        newNode.next = top;
        top = newNode;
        size++;
    }

    public T pop() {
        if (isEmpty()) {
            ConsoleUI.printError("Stack is empty. Cannot pop element.");
            return null;
        }
        T value = top.data;
        top = top.next;
        size--;
        return value;
    }

    public T peek() {
        if (isEmpty()) {
            ConsoleUI.printError("Stack is empty. Nothing to peek.");
            return null;
        }
        return top.data;
    }

    public int size() {
        return size;
    }

    public void display() {
        if (isEmpty()) {
            ConsoleUI.printInfo("Stack is empty.");
            return;
        }

        // booking stack is shown in table format
        if (top.data instanceof Booking) {
            displayBookingStack();
            return;
        }

        // display for other data types
        ConsoleUI.printInfo("Stack contents (top to bottom):");
        Node<T> current = top;
        int index = 1;
        while (current != null) {
            System.out.println("  " + index + ". " + current.data);
            current = current.next;
            index++;
        }
    }

    private void displayBookingStack() {
        ConsoleUI.printHeader("CONFIRMED APPOINTMENTS (Stack - Most Recent on Top)");

        int[] widths = {14, 16, 28, 28, 14, 16};
        String[] headers = {"Booking ID", "Date", "Patient", "Doctor", "Time", "Status"};

        // Top border
        System.out.print(ConsoleUI.BLUE + "┌");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┬" : "┐");
        }
        System.out.println(ConsoleUI.RESET);

        // Header row
        System.out.print(ConsoleUI.BLUE + "│" + ConsoleUI.RESET);
        for (int i = 0; i < headers.length; i++) {
            System.out.printf(" %-" + (widths[i] - 2) + "s " + ConsoleUI.BLUE + "│" + ConsoleUI.RESET, headers[i]);
        }
        System.out.println();

        // Header separator
        System.out.print(ConsoleUI.BLUE + "├");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┼" : "┤");
        }
        System.out.println(ConsoleUI.RESET);

        // Data rows (top to bottom = most recent first)
        Node<T> current = top;
        int rowIndex = 0;
        while (current != null) {
            Booking b = (Booking) current.data;
            String bg = (rowIndex % 2 == 0) ? ConsoleUI.RESET : "\u001B[48;5;237m";
            rowIndex++;

            String statusColor = "CONFIRMED".equals(b.getStatus()) ? ConsoleUI.GREEN :
                    "WAITING".equals(b.getStatus()) ? ConsoleUI.YELLOW :
                    "CANCELLED".equals(b.getStatus()) ? ConsoleUI.RED : ConsoleUI.RESET;

            System.out.print(bg + "│" + ConsoleUI.RESET);
            System.out.printf(" %-" + (widths[0] - 2) + "s " + bg + "│" + ConsoleUI.RESET, b.getBookingID());
            System.out.printf(" %-" + (widths[1] - 2) + "s " + bg + "│" + ConsoleUI.RESET,
                    b.getSchedule().getScheduleTime().toLocalDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
            System.out.printf(" %-" + (widths[2] - 2) + "s " + bg + "│" + ConsoleUI.RESET, b.getPatient().getName());
            System.out.printf(" %-" + (widths[3] - 2) + "s " + bg + "│" + ConsoleUI.RESET, formatDoctorName(b.getDoctor()));
            System.out.printf(" %-" + (widths[4] - 2) + "s " + bg + "│" + ConsoleUI.RESET, b.getTimeSlot());
            System.out.printf(" %s%-" + (widths[5] - 2) + "s%s " + bg + "│" + ConsoleUI.RESET, statusColor, b.getStatus(), ConsoleUI.RESET);
            System.out.println();

            current = current.next;
        }

        // Bottom border
        System.out.print(ConsoleUI.BLUE + "└");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┴" : "┘");
        }
        System.out.println(ConsoleUI.RESET);
    }

    // avoid duplicate Dr. prefix
    private String formatDoctorName(model.Doctor doctor) {
        if (doctor == null) return "Unknown Doctor";
        String name = doctor.getName();
        return name.startsWith("Dr. ") ? name : "Dr. " + name;
    }
}
