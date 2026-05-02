package xyz.hnd.dsa.ds;

import java.time.format.DateTimeFormatter;
import xyz.hnd.dsa.app.ConsoleUI;
import xyz.hnd.dsa.model.Booking;

public class LinkedQueue<T> {

    private static class Node<E> {
        E data;
        Node<E> next;

        Node(E data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    public LinkedQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }

    public void enqueue(T value) {
        Node<T> newNode = new Node<>(value);
        if (rear == null) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    public T dequeue() {
        if (isEmpty()) {
            ConsoleUI.printError("Queue is empty. Cannot dequeue.");
            return null;
        }
        T value = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return value;
    }

    public T peek() {
        if (isEmpty()) {
            ConsoleUI.printError("Queue is empty. Nothing to peek.");
            return null;
        }
        return front.data;
    }

    public void display() {
        if (isEmpty()) {
            ConsoleUI.printInfo("Queue is empty.");
            return;
        }

        // booking queue is shown in table format
        if (front.data instanceof Booking) {
            displayBookingQueue();
            return;
        }

        // display for other data types
        ConsoleUI.printInfo("Queue contents (front to rear):");
        Node<T> current = front;
        int index = 1;
        while (current != null) {
            System.out.println("  " + index + ". " + current.data);
            current = current.next;
            index++;
        }
    }

    // display for booking queue
    @SuppressWarnings("unchecked")
    private void displayBookingQueue() {
        ConsoleUI.printHeader("WAITING LIST (Queue - Front to Rear)");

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

        // Data rows
        Node<T> current = front;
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
    private String formatDoctorName(xyz.hnd.dsa.model.Doctor doctor) {
        if (doctor == null) return "Unknown Doctor";
        String name = doctor.getName();
        return name.startsWith("Dr. ") ? name : "Dr. " + name;
    }
}