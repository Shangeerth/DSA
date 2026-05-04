package service;

import java.time.format.DateTimeFormatter;
import java.util.UUID;

import app.ConsoleUI;
import ds.LinkedListImpl;
import ds.LinkedQueue;
import ds.LinkedStack;
import model.Booking;
import model.Doctor;
import model.Patient;
import model.Schedule;


public class AppointmentService {

    private final DB db;
    private final LinkedListImpl<Booking> bookingHistory = new LinkedListImpl<>();

    private Schedule currentSchedule;
    private LinkedStack<Booking> confirmedStack;
    private final PendingQueueList pendingQueues = new PendingQueueList();

    public AppointmentService(DB db) {
        this.db = db;
    }

    private String formatDoctorName(Doctor doctor) {
        if (doctor == null) return "Unknown Doctor";
        String name = doctor.getName();
        return name.startsWith("Dr. ") ? name : "Dr. " + name;
    }

    private void setCurrentSchedule(Schedule schedule) {
        if (this.currentSchedule != schedule) {
            this.currentSchedule = schedule;
            this.confirmedStack = new LinkedStack<>(schedule.getMaxPatients());
        }
    }

    public void bookAppointment(String patientId, String scheduleId, int slotNumber) {
        Patient patient = db.findPatientById(patientId);
        Schedule schedule = db.findScheduleById(scheduleId);
        if (patient == null || schedule == null) {
            ConsoleUI.printError("Invalid patient or schedule ID.");
            return;
        }
        bookAppointment(patient, schedule, slotNumber); 
    }

    public void bookAppointment(Patient patient, Schedule schedule, int slotNumber) {
        if (patient == null || schedule == null) {
            ConsoleUI.printError("Invalid patient or schedule object.");
            return;
        }

        setCurrentSchedule(schedule);
        LinkedListImpl<String> availableSlots = schedule.getAvailableSlots();
        Doctor doctor = schedule.getDoctor();
        String bookingId = UUID.randomUUID().toString().substring(0, 8);
        long timestamp = System.currentTimeMillis();

        if (!availableSlots.isEmpty() && slotNumber >= 1 && slotNumber <= availableSlots.size()) {
            String timeSlot = availableSlots.get(slotNumber - 1);
            Booking booking = new Booking(bookingId, patient, doctor, schedule, timeSlot, "CONFIRMED");
            booking.setTimestamp(timestamp);

            if (!confirmedStack.isFull()) {
                confirmedStack.push(booking);
                schedule.removeSlot(timeSlot);
                bookingHistory.add(booking);
                ConsoleUI.printSuccess("Appointment booked successfully!");
                ConsoleUI.printInfo("Patient: " + patient.getName() + " | Time: " + timeSlot +
                                   " | Doctor: " + formatDoctorName(doctor));
            } else {
                addToPendingQueue(schedule.getId(), bookingId, patient, doctor, schedule, timestamp);
            }
        } else {
            addToPendingQueue(schedule.getId(), bookingId, patient, doctor, schedule, timestamp);
        }
    }

    // New overload: book by explicit time string (e.g., "09:10")
    public void bookAppointment(Patient patient, Schedule schedule, String timeSlot) {
        if (patient == null || schedule == null || timeSlot == null) {
            ConsoleUI.printError("Invalid patient, schedule, or time slot.");
            return;
        }

        setCurrentSchedule(schedule);
        LinkedListImpl<String> availableSlots = schedule.getAvailableSlots();
        Doctor doctor = schedule.getDoctor();
        String bookingId = UUID.randomUUID().toString().substring(0, 8);
        long timestamp = System.currentTimeMillis();

        if (availableSlots.contains(timeSlot)) {
            if (!confirmedStack.isFull()) {
                Booking booking = new Booking(bookingId, patient, doctor, schedule, timeSlot, "CONFIRMED");
                booking.setTimestamp(timestamp);
                confirmedStack.push(booking);
                schedule.removeSlot(timeSlot);
                bookingHistory.add(booking);
                ConsoleUI.printSuccess("Appointment booked successfully!");
                ConsoleUI.printInfo("Patient: " + patient.getName() + " | Time: " + timeSlot +
                                   " | Doctor: " + formatDoctorName(doctor));
            } else {
                addToPendingQueue(schedule.getId(), bookingId, patient, doctor, schedule, timestamp);
            }
        } else {
            addToPendingQueue(schedule.getId(), bookingId, patient, doctor, schedule, timestamp);
        }
    }

    private void addToPendingQueue(String scheduleId, String bookingId, Patient patient, Doctor doctor,
                                   Schedule schedule, long timestamp) {
        Booking pendingBooking = new Booking(bookingId, patient, doctor, schedule, "N/A", "WAITING");
        pendingBooking.setTimestamp(timestamp);
        pendingQueues.addOrEnqueue(scheduleId, pendingBooking);
        bookingHistory.add(pendingBooking);

        ConsoleUI.printWarning("No time slots available for this schedule.");
        ConsoleUI.printWarning(patient.getName() + " has been added to the waiting list for " +
                            formatDoctorName(doctor) + " on " +
                            schedule.getScheduleTime().toLocalDate());
        ConsoleUI.printInfo("You will be automatically assigned when a slot becomes available.");
    }

    public void cancelAppointmentById(String bookingId) {
        Booking target = findBookingById(bookingId);
        if (target == null || !"CONFIRMED".equalsIgnoreCase(target.getStatus())) {
            ConsoleUI.printError("No confirmed booking found with ID: " + bookingId);
            return;
        }

        String freedTimeSlot = target.getTimeSlot();
        Schedule schedule = target.getSchedule();
        target.setStatus("CANCELLED");
        schedule.addSlot(freedTimeSlot);
        removeFromConfirmedStack(bookingId);

        ConsoleUI.printSuccess("Appointment " + bookingId + " cancelled.");
        ConsoleUI.printInfo("Time slot " + freedTimeSlot + " is now available again.");

        promoteFromPendingQueue(schedule.getId(), freedTimeSlot);
    }

    public void requestReschedule(String bookingId, String newScheduleId, String newTimeSlot) {
        Booking original = findBookingById(bookingId);
        if (original == null || !"CONFIRMED".equalsIgnoreCase(original.getStatus())) {
            ConsoleUI.printError("No confirmed booking found with ID: " + bookingId);
            return;
        }

        Schedule newSchedule = db.findScheduleById(newScheduleId);
        if (newSchedule == null) {
            ConsoleUI.printError("Invalid new schedule.");
            return;
        }

        // Free old slot
        String freedTimeSlot = original.getTimeSlot();
        Schedule oldSchedule = original.getSchedule();
        oldSchedule.addSlot(freedTimeSlot);
        removeFromConfirmedStack(bookingId);
        setCurrentSchedule(newSchedule);
        Doctor doctor = newSchedule.getDoctor();
        long timestamp = original.getTimestamp();

        if (newSchedule.getAvailableSlots().contains(newTimeSlot)) {
            Booking newBooking = new Booking(original.getBookingID(), original.getPatient(),
                    doctor, newSchedule, newTimeSlot, "CONFIRMED");
            newBooking.setTimestamp(timestamp);

            if (!confirmedStack.isFull()) {
                confirmedStack.push(newBooking);
                newSchedule.removeSlot(newTimeSlot);
                bookingHistory.add(newBooking);
                ConsoleUI.printSuccess("Reschedule successful!");
                ConsoleUI.printInfo("New appointment: " + newTimeSlot + " with " + formatDoctorName(doctor));
            } else {
                addToPendingQueue(newScheduleId, original.getBookingID(), original.getPatient(), doctor, newSchedule, timestamp);
            }
        } else {
            addToPendingQueue(newScheduleId, original.getBookingID(), original.getPatient(), doctor, newSchedule, timestamp);
        }

        promoteFromPendingQueue(oldSchedule.getId(), freedTimeSlot);
    }

    public boolean addFeedback(String bookingId, String patientId, String feedback) {
        if (bookingId == null || bookingId.isBlank() || feedback == null || feedback.isBlank()) {
            ConsoleUI.printError("Booking ID and feedback cannot be empty.");
            return false;
        }

        Booking booking = findBookingById(bookingId.trim());
        if (booking == null) {
            ConsoleUI.printError("No booking found with ID: " + bookingId);
            return false;
        }

        if (patientId == null || !booking.getPatient().getId().equalsIgnoreCase(patientId)) {
            ConsoleUI.printError("You can only give feedback for your own appointments.");
            return false;
        }

        String status = booking.getStatus();
        boolean eligible = "CONFIRMED".equalsIgnoreCase(status)
                || "COMPLETED".equalsIgnoreCase(status)
                || "DONE".equalsIgnoreCase(status);
        if (!eligible) {
            ConsoleUI.printError("Feedback is allowed only for confirmed or completed appointments.");
            return false;
        }

        booking.setFeedback(feedback.trim());
        ConsoleUI.printSuccess("Feedback submitted for booking " + bookingId + ".");
        return true;
    }

    private Booking findBookingById(String bookingId) {
        for (Booking b : bookingHistory) {
            if (b.getBookingID().equalsIgnoreCase(bookingId)) {
                return b;
            }
        }
        return null;
    }

    private void removeFromConfirmedStack(String bookingId) {
        LinkedStack<Booking> temp = new LinkedStack<>(confirmedStack.size() + 5);
        Booking popped;
        while ((popped = confirmedStack.pop()) != null) {
            if (!popped.getBookingID().equalsIgnoreCase(bookingId)) {
                temp.push(popped);
            }
        }
        confirmedStack = new LinkedStack<>(currentSchedule.getMaxPatients());
        while ((popped = temp.pop()) != null) {
            confirmedStack.push(popped);
        }
    }

    private void promoteFromPendingQueue(String scheduleId, String specificSlot) {
        LinkedQueue<Booking> queue = pendingQueues.getQueue(scheduleId);
        if (queue == null || queue.isEmpty()) return;

        Schedule schedule = db.findScheduleById(scheduleId);
        if (schedule == null) return;

        setCurrentSchedule(schedule);
        if (confirmedStack.isFull()) return;

        Booking next = queue.dequeue();
        if (next == null) return;

        Patient promotedPatient = next.getPatient();
        String timeSlot = (specificSlot != null) ? specificSlot : 
                          schedule.getAvailableSlots().isEmpty() ? null : schedule.getAvailableSlots().get(0);

        if (timeSlot == null) {
            queue.enqueue(next);
            return;
        }

        String newBookingId = UUID.randomUUID().toString().substring(0, 8);
        Booking confirmed = new Booking(newBookingId, promotedPatient, schedule.getDoctor(),
                schedule, timeSlot, "CONFIRMED");
        confirmed.setTimestamp(next.getTimestamp());

        confirmedStack.push(confirmed);
        schedule.removeSlot(timeSlot);
        bookingHistory.add(confirmed);

        ConsoleUI.printSuccess("Patient " + promotedPatient.getName() + " has been promoted from waiting list!");
        ConsoleUI.printInfo("Assigned time: " + timeSlot + " with " + formatDoctorName(schedule.getDoctor()));
    }

    public void viewConfirmedAppointments() {
        ConsoleUI.printHeader("CONFIRMED APPOINTMENTS (Stack - Most Recent on Top)");
        if (confirmedStack == null || confirmedStack.isEmpty()) {
            ConsoleUI.printInfo("No confirmed appointments.");
            return;
        }

        LinkedListImpl<Booking> bookings = new LinkedListImpl<>();
        LinkedStack<Booking> tempStack = new LinkedStack<>(confirmedStack.size());
        while (!confirmedStack.isEmpty()) {
            Booking b = confirmedStack.pop();
            bookings.add(b);
            tempStack.push(b);
        }
        while (!tempStack.isEmpty()) {
            confirmedStack.push(tempStack.pop());
        }

        displayBookingTable(bookings, "CONFIRMED APPOINTMENTS");
    }

    public void viewWaitingList() {
        ConsoleUI.printHeader("PENDING QUEUES (Per Schedule)");
        boolean hasPending = false;
        PendingQueueNode current = pendingQueues.head;
        while (current != null) {
            LinkedQueue<Booking> q = current.queue;
            if (!q.isEmpty()) {
                hasPending = true;
                Schedule s = db.findScheduleById(current.scheduleId);
                String doctorName = s != null ? formatDoctorName(s.getDoctor()) + " - " + s.getScheduleTime().toLocalDate() : "Unknown";
                System.out.println("\n→ Waiting for " + doctorName + " (" + q.size() + " patient(s)):");
                q.display();
            }
            current = current.next;
        }
        if (!hasPending) {
            ConsoleUI.printInfo("No patients in any pending queue.");
        }
    }

    public void viewBookingHistory() {
        displayBookingTable(bookingHistory, "FULL BOOKING HISTORY");
    }

    private void displayBookingTable(LinkedListImpl<Booking> bookings, String title) {
        if (bookings.isEmpty()) {
            ConsoleUI.printInfo("No bookings to display.");
            return;
        }

        ConsoleUI.printHeader(title);
        int[] widths = {14, 16, 28, 28, 14, 16};
        String[] headers = {"Booking ID", "Date", "Patient", "Doctor", "Time", "Status"};

        System.out.print(ConsoleUI.BLUE + "┌");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┬" : "┐");
        }
        System.out.println(ConsoleUI.RESET);

        System.out.print(ConsoleUI.BLUE + "│" + ConsoleUI.RESET);
        for (int i = 0; i < headers.length; i++) {
            System.out.printf(" %-" + (widths[i] - 2) + "s " + ConsoleUI.BLUE + "│" + ConsoleUI.RESET, headers[i]);
        }
        System.out.println();

        System.out.print(ConsoleUI.BLUE + "├");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┼" : "┤");
        }
        System.out.println(ConsoleUI.RESET);

        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            String bg = (i % 2 == 0) ? ConsoleUI.RESET : "\u001B[48;5;237m";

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

        System.out.print(ConsoleUI.BLUE + "└");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┴" : "┘");
        }
        System.out.println(ConsoleUI.RESET);
    }

    public LinkedListImpl<Booking> getBookingHistory() {
        return bookingHistory;
    }

    // Custom classes to replace Map + PriorityQueue
    private static class PendingQueueNode {
        String scheduleId;
        LinkedQueue<Booking> queue;
        PendingQueueNode next;

        PendingQueueNode(String scheduleId) {
            this.scheduleId = scheduleId;
            this.queue = new LinkedQueue<>();
        }
    }

    private static class PendingQueueList {
        PendingQueueNode head;

        void addOrEnqueue(String scheduleId, Booking booking) {
            PendingQueueNode current = head;
            while (current != null) {
                if (current.scheduleId.equals(scheduleId)) {
                    current.queue.enqueue(booking);
                    return;
                }
                current = current.next;
            }
            PendingQueueNode newNode = new PendingQueueNode(scheduleId);
            newNode.queue.enqueue(booking);
            newNode.next = head;
            head = newNode;
        }

        LinkedQueue<Booking> getQueue(String scheduleId) {
            PendingQueueNode current = head;
            while (current != null) {
                if (current.scheduleId.equals(scheduleId)) {
                    return current.queue;
                }
                current = current.next;
            }
            return null;
        }
    }
}