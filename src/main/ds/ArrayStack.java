package xyz.hnd.dsa.ds;

import java.time.format.DateTimeFormatter;
import xyz.hnd.dsa.app.ConsoleUI;
import xyz.hnd.dsa.model.Booking;

public class ArrayStack<T> {

    private T[] elements;
    private int top;
    private int capacity;

    @SuppressWarnings("unchecked")
    public ArrayStack(int capacity) {
        this.capacity = capacity;
        this.elements = (T[]) new Object[capacity];
        this.top = -1;
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == capacity - 1;
    }

    public void push(T value) {
        if (isFull()) {
            ConsoleUI.printError("Stack is full. Cannot push element.");
            return;
        }
        elements[++top] = value;
    }

    public T pop() {
        if (isEmpty()) {
            ConsoleUI.printError("Stack is empty. Cannot pop element.");
            return null;
        }
        T value = elements[top];
        elements[top] = null;
        top--;
        return value;
    }

    public T peek() {
        if (isEmpty()) {
            ConsoleUI.printError("Stack is empty. Nothing to peek.");
            return null;
        }
        return elements[top];
    }

    public int size() {
        return top + 1;
    }

    public void display() {
        if (isEmpty()) {
            ConsoleUI.printInfo("Stack is empty.");
            return;
        }

        // booking stack is shown in table format
        if (elements[top] instanceof Booking) {
            displayBookingStack();
            return;
        }

        // display for other data types
        ConsoleUI.printInfo("Stack contents (top to bottom):");
        for (int i = top; i >= 0; i--) {
            System.out.println("  " + (top - i + 1) + ". " + elements[i]);
        }
    }

    @SuppressWarnings("unchecked")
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
        for (int i = top; i >= 0; i--) {
            Booking b = (Booking) elements[i];
            String bg = ((top - i) % 2 == 0) ? ConsoleUI.RESET : "\u001B[48;5;237m";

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
    private String formatDoctorName(xyz.hnd.dsa.model.Doctor doctor) {
        if (doctor == null) return "Unknown Doctor";
        String name = doctor.getName();
        return name.startsWith("Dr. ") ? name : "Dr. " + name;
    }
}