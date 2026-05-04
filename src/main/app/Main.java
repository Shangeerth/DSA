package app;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import ds.LinkedListImpl;
import ds.LinkedStack;
import graph.BellmanFord;
import graph.Dijkstra;
import graph.Graph;
import model.Booking;
import model.Doctor;
import model.MedicalHistory;
import model.Patient;
import model.Schedule;
import service.AppointmentService;
import service.AuthService;
import service.DB;
import service.DoctorService;
import service.PatientService;
import service.ReportService;
import service.ScheduleService;
import service.SortingService;

public class Main {

    public static void main(String[] args) {
        // Rich Welcome Banner
        System.out.println(ConsoleUI.PURPLE + ConsoleUI.BOLD);
        System.out.println("    ╔═══════════════════════════════════════════════════════════╗");
        System.out.println("    ║       WELCOME TO XYZ HEALTHCARE CHANNELLING SYSTEM        ║");
        System.out.println("    ║               Advanced Doctor Appointment System          ║");
        System.out.println("    ║                     December 2025 Edition                 ║");
        System.out.println("    ╚═══════════════════════════════════════════════════════════╝" + ConsoleUI.RESET);
        ConsoleUI.printInfo("Providing seamless patient-doctor connection with modern features.\n");

        DB db = new DB();
        AppointmentService appointmentService = new AppointmentService(db);
        SortingService sortingService = new SortingService();
        AuthService authService = new AuthService(db);
        ReportService reportService = new ReportService(db);
        Dijkstra dijkstra = new Dijkstra();
        BellmanFord bellmanFord = new BellmanFord();
        PatientService patientService = new PatientService(db);
        DoctorService doctorService = new DoctorService(db);
        ScheduleService scheduleService = new ScheduleService(db);

        boolean exit = false;
        while (!exit) {
            printRoleMenu();
            int choice = ConsoleUI.readInt("Select your role: ");

            switch (choice) {
                case 1:
                    handlePatientAccess(db, appointmentService, authService, sortingService, patientService);
                    break;
                case 2:
                    handleDoctorLogin(appointmentService, authService);
                    break;
                case 3:
                    handleAdminLogin(db, sortingService, appointmentService,
                            authService, reportService, dijkstra, bellmanFord,
                            patientService, doctorService, scheduleService);
                    break;
                case 4:
                    ConsoleUI.printSuccess("Thank you for using XYZ Healthcare System. Goodbye!");
                    exit = true;
                    break;
                default:
                    ConsoleUI.printError("Invalid choice. Please try again.");
            }
        }
    }

    private static void printRoleMenu() {
        ConsoleUI.printHeader("MAIN MENU - CHOOSE YOUR ROLE");
        MenuRenderer.printOption(1, "Patient Access");
        MenuRenderer.printOption(2, "Doctor Login");
        MenuRenderer.printOption(3, "Admin Login");
        MenuRenderer.printOption(4, "Exit System");
        System.out.println();
    }

    private static String formatDoctorName(Doctor doctor) {
        if (doctor == null) return "Unknown Doctor";
        String name = doctor.getName();
        return name.startsWith("Dr. ") ? name : "Dr. " + name;
    }

    private static void handlePatientAccess(DB db, AppointmentService appointmentService,
                                            AuthService authService, SortingService sortingService,
                                            PatientService patientService) {
        boolean back = false;
        while (!back) {
            ConsoleUI.printHeader("PATIENT ACCESS");
            MenuRenderer.printOption(1, "Login to Existing Account");
            MenuRenderer.printOption(2, "Create New Account");
            MenuRenderer.printOption(3, "Back to Main Menu");

            int choice = ConsoleUI.readInt("Choose option: ");

            switch (choice) {
                case 1:
                    String email = ConsoleUI.readLine("Enter Email: ");
                    String password = ConsoleUI.readLine("Enter Password: ");

                    Patient patient = authService.loginPatient(email, password);
                    if (patient == null) {
                        ConsoleUI.printError("Invalid email or password. Access denied.");
                        ConsoleUI.pause();
                    } else {
                        ConsoleUI.printSuccess("Login successful! Welcome back, " + patient.getName() + "!");
                        patientMenu(db, appointmentService, patient, sortingService);
                    }
                    break;
                case 2:
                    patientService.registerPatientCLI();
                    ConsoleUI.pause();
                    break;
                case 3:
                    back = true;
                    break;
                default:
                    ConsoleUI.printError("Invalid option.");
            }
        }
    }

    private static void patientMenu(DB db, AppointmentService appointmentService,
                                    Patient loggedInPatient, SortingService sortingService) {
        boolean back = false;
        while (!back) {
            ConsoleUI.printHeader("PATIENT PORTAL - " + loggedInPatient.getName());
            MenuRenderer.printOption(1, "Search Doctors by Specialization");
            MenuRenderer.printOption(2, "View All Available Schedules");
            MenuRenderer.printOption(3, "Book New Appointment");
            MenuRenderer.printOption(4, "My Booking History");
            MenuRenderer.printOption(5, "Cancel Appointment");
            MenuRenderer.printOption(6, "Request Reschedule");
            MenuRenderer.printOption(7, "Logout");
            MenuRenderer.printOption(8, "View Details");

            int choice = ConsoleUI.readInt("Choose option: ");

            switch (choice) {
                case 1:
                    searchDoctorBySpecialization(db);
                    break;
                case 2:
                    viewAllSchedulesTable(db.getSchedules());
                    break;
                case 3:
                    bookAppointmentFlow(db, appointmentService, loggedInPatient, sortingService);
                    break;
                case 4:
                    viewMyBookingHistory(appointmentService, loggedInPatient);
                    break;
                case 5:
                    cancelAppointmentFlow(appointmentService, loggedInPatient);
                    break;
                case 6:
                    requestRescheduleFlow(db, appointmentService, loggedInPatient);
                    break;
                case 7:
                    ConsoleUI.printInfo("Logging out...");
                    back = true;
                    break;
                case 8:
                    patientDetailsMenu(appointmentService, loggedInPatient);
                    break;
                default:
                    ConsoleUI.printError("Invalid option.");
            }
            if (choice != 7) ConsoleUI.pause();
        }
    }

    private static void patientDetailsMenu(AppointmentService appointmentService, Patient patient) {
        boolean back = false;
        while (!back) {
            ConsoleUI.printHeader("PATIENT DETAILS - " + patient.getName());
            MenuRenderer.printOption(1, "View Profile Details");
            MenuRenderer.printOption(2, "View Medical Conditions");
            MenuRenderer.printOption(3, "View All Appointment History");
            MenuRenderer.printOption(4, "View Confirmed Appointments");
            MenuRenderer.printOption(5, "View Cancelled Appointments");
            MenuRenderer.printOption(6, "Give Feedback for Appointment");
            MenuRenderer.printOption(7, "Back to Patient Menu");

            int choice = ConsoleUI.readInt("Choose option: ");

            switch (choice) {
                case 1:
                    printPatientProfile(patient);
                    break;
                case 2:
                    printMedicalConditions(patient);
                    break;
                case 3:
                    displayPatientBookingTable(filterBookingsByPatient(appointmentService.getBookingHistory(), patient),
                            "MY APPOINTMENT HISTORY");
                    break;
                case 4:
                    displayPatientBookingTable(filterBookingsByPatientAndStatus(appointmentService.getBookingHistory(), patient, "CONFIRMED"),
                            "MY CONFIRMED APPOINTMENTS");
                    break;
                case 5:
                    displayPatientBookingTable(filterBookingsByPatientAndStatus(appointmentService.getBookingHistory(), patient, "CANCELLED"),
                            "MY CANCELLED APPOINTMENTS");
                    break;
                case 6:
                    giveFeedbackForAppointment(appointmentService, patient);
                    break;
                case 7:
                    back = true;
                    break;
                default:
                    ConsoleUI.printError("Invalid option.");
            }

            if (!back) {
                ConsoleUI.pause();
            }
        }
    }

    private static void printPatientProfile(Patient patient) {
        ConsoleUI.printHeader("PATIENT PROFILE");
        System.out.println("ID: " + patient.getId());
        System.out.println("Name: " + patient.getName());
        System.out.println("Age: " + patient.getAge());
        System.out.println("Mobile: " + patient.getMobileNo());
        System.out.println("Email: " + patient.getEmailID());
        System.out.println("City: " + patient.getCity());
        System.out.println("Medical Record Count: " + patient.getMedicalHistory().size());
    }

    private static void printMedicalConditions(Patient patient) {
        ConsoleUI.printHeader("MEDICAL CONDITIONS - " + patient.getName());
        if (patient.getMedicalHistory().isEmpty()) {
            ConsoleUI.printInfo("No medical conditions recorded.");
            return;
        }

        for (MedicalHistory history : patient.getMedicalHistory()) {
            System.out.println("- " + history.getCondition() + " | Diagnosed: " + history.getDiagnosisDate() +
                    " | Treatment: " + history.getTreatment());
        }
    }

    private static void giveFeedbackForAppointment(AppointmentService appointmentService, Patient patient) {
        LinkedListImpl<Booking> eligible = filterBookingsByPatientAndStatus(appointmentService.getBookingHistory(), patient, "CONFIRMED");
        LinkedListImpl<Booking> completed = filterBookingsByPatientAndStatus(appointmentService.getBookingHistory(), patient, "COMPLETED");
        LinkedListImpl<Booking> done = filterBookingsByPatientAndStatus(appointmentService.getBookingHistory(), patient, "DONE");

        LinkedListImpl<Booking> feedbackTargets = new LinkedListImpl<>();
        for (Booking booking : eligible) {
            feedbackTargets.add(booking);
        }
        for (Booking booking : completed) {
            feedbackTargets.add(booking);
        }
        for (Booking booking : done) {
            feedbackTargets.add(booking);
        }

        if (feedbackTargets.isEmpty()) {
            ConsoleUI.printInfo("No confirmed/completed appointments are available for feedback.");
            return;
        }

        displayPatientBookingTable(feedbackTargets, "FEEDBACK ELIGIBLE APPOINTMENTS");
        String bookingId = ConsoleUI.readLine("Enter Booking ID to give feedback (or blank to cancel): ");
        if (bookingId == null || bookingId.isBlank()) {
            ConsoleUI.printInfo("Feedback was cancelled by user.");
            return;
        }

        String feedback = ConsoleUI.readLine("Enter your feedback: ");
        if (feedback == null || feedback.isBlank()) {
            ConsoleUI.printError("Feedback cannot be empty.");
            return;
        }

        appointmentService.addFeedback(bookingId.trim(), patient.getId(), feedback.trim());
    }

    private static LinkedListImpl<Booking> filterBookingsByPatient(LinkedListImpl<Booking> bookings, Patient patient) {
        LinkedListImpl<Booking> filtered = new LinkedListImpl<>();
        for (Booking booking : bookings) {
            if (booking.getPatient().getId().equalsIgnoreCase(patient.getId())) {
                filtered.add(booking);
            }
        }
        return filtered;
    }

    private static LinkedListImpl<Booking> filterBookingsByPatientAndStatus(LinkedListImpl<Booking> bookings,
                                                                            Patient patient, String status) {
        LinkedListImpl<Booking> filtered = new LinkedListImpl<>();
        for (Booking booking : bookings) {
            if (booking.getPatient().getId().equalsIgnoreCase(patient.getId())
                    && status.equalsIgnoreCase(booking.getStatus())) {
                filtered.add(booking);
            }
        }
        return filtered;
    }

    private static void displayPatientBookingTable(LinkedListImpl<Booking> bookings, String title) {
        if (bookings.isEmpty()) {
            ConsoleUI.printHeader(title);
            ConsoleUI.printInfo("No records found.");
            return;
        }

        ConsoleUI.printHeader(title + "  [FB = feedback submitted]");

        int[] widths = {14, 16, 28, 28, 14, 24};
        String[] headers = {"Booking ID", "Date", "Patient", "Doctor", "Time", "Status / FB"};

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

            String marker = (b.getFeedback() != null && !b.getFeedback().isBlank()) ? " [FB]" : "";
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
            String statusText = b.getStatus() + marker;
            System.out.printf(" %s%-" + (widths[5] - 2) + "s%s " + bg + "│" + ConsoleUI.RESET, statusColor, statusText, ConsoleUI.RESET);
            System.out.println();
        }

        System.out.print(ConsoleUI.BLUE + "└");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┴" : "┘");
        }
        System.out.println(ConsoleUI.RESET);
    }

    private static void searchDoctorBySpecialization(DB db) {
        String spec = ConsoleUI.readLine("Enter specialization (e.g., Cardiologist): ");
        ConsoleUI.printInfo("Searching for " + spec + "...");

        LinkedListImpl<Schedule> matches = new LinkedListImpl<>();
        for (Schedule s : db.getSchedules()) {
            if (s.getDoctor().getSpecialization().equalsIgnoreCase(spec)) {
                matches.add(s);
            }
        }

        if (matches.isEmpty()) {
            ConsoleUI.printWarning("No available schedules found for " + spec + ".");
        } else {
            viewAllSchedulesTable(matches);
        }
    }

    private static void viewAllSchedulesTable(LinkedListImpl<Schedule> schedules) {
        if (schedules.isEmpty()) {
            ConsoleUI.printWarning("No schedules available at this time.");
            return;
        }

        ConsoleUI.printHeader("AVAILABLE APPOINTMENT SCHEDULES");

        int[] widths = {4, 10, 30, 20, 18, 16, 14};
        String[] headers = {"#", "ID", "Doctor", "Specialization", "Date", "Fee (Rs.)", "Slots Left"};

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

        for (int i = 0; i < schedules.size(); i++) {
            Schedule s = schedules.get(i);
            String bg = (i % 2 == 0) ? ConsoleUI.RESET : "\u001B[48;5;237m";

            System.out.print(bg + "│" + ConsoleUI.RESET);
            System.out.printf(" %-" + (widths[0] - 2) + "d " + bg + "│" + ConsoleUI.RESET, i + 1);
            System.out.printf(" %-" + (widths[1] - 2) + "s " + bg + "│" + ConsoleUI.RESET, s.getId());
            System.out.printf(" %-" + (widths[2] - 2) + "s " + bg + "│" + ConsoleUI.RESET, formatDoctorName(s.getDoctor()));
            System.out.printf(" %-" + (widths[3] - 2) + "s " + bg + "│" + ConsoleUI.RESET, s.getDoctor().getSpecialization());
            System.out.printf(" %-" + (widths[4] - 2) + "s " + bg + "│" + ConsoleUI.RESET,
                    s.getScheduleTime().toLocalDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
            System.out.printf(" %," + (widths[5] - 2) + ".2f " + bg + "│" + ConsoleUI.RESET, s.getDoctor().getFeePerConsultation());

            String slotsText = String.format("%d / %d", s.getAvailableSlots().size(), s.getMaxPatients());
            System.out.printf(" %-" + (widths[6] - 2) + "s " + bg + "│" + ConsoleUI.RESET, slotsText);

            System.out.println();
        }

        System.out.print(ConsoleUI.BLUE + "└");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┴" : "┘");
        }
        System.out.println(ConsoleUI.RESET);
    }

    private static void bookAppointmentFlow(DB db, AppointmentService appointmentService, Patient patient, SortingService sortingService) {
        LinkedListImpl<Schedule> schedules = db.getSchedules();
        if (schedules.isEmpty()) {
            ConsoleUI.printWarning("No schedules available.");
            return;
        }

        viewAllSchedulesTable(schedules);

        String input = ConsoleUI.readLine("Enter row number to select (0 to cancel): ");
        if (input == null || input.trim().isEmpty() || "0".equals(input.trim())) {
            ConsoleUI.printInfo("Appointment booking was cancelled by user.");
            return;
        }

        try {
            int row = Integer.parseInt(input.trim());
            if (row < 1 || row > schedules.size()) {
                ConsoleUI.printError("Invalid row number.");
                return;
            }
            Schedule schedule = schedules.get(row - 1);

            LinkedListImpl<String> availableSlots = schedule.getAvailableSlots();
            if (availableSlots.isEmpty()) {
                // no slots left, add patient to waiting flow
                appointmentService.bookAppointment(patient, schedule, 1);
                return;
            }

            // Ask patient if they want slots sorted (selection sort)
            System.out.println("\nWould you like to sort available time slots?");
            MenuRenderer.printOption(1, "Earliest to Latest (AM → PM)");
            MenuRenderer.printOption(2, "Latest to Earliest (PM → AM)");
            MenuRenderer.printOption(3, "Keep current order");
            int sortSlotsChoice = ConsoleUI.readInt("Enter choice: ");

            LinkedListImpl<String> displaySlots = new LinkedListImpl<>();
            for (String slot : availableSlots) {
                displaySlots.add(slot);
            }
            if (sortSlotsChoice == 1) {
                displaySlots = sortingService.selectionSortSlots(displaySlots, true);
            } else if (sortSlotsChoice == 2) {
                displaySlots = sortingService.selectionSortSlots(displaySlots, false);
            }

            System.out.println("\n" + ConsoleUI.CYAN + "Available Time Slots:" + ConsoleUI.RESET);
            for (int i = 0; i < displaySlots.size(); i++) {
                System.out.println(ConsoleUI.CYAN + (i + 1) + ". " + displaySlots.get(i) + ConsoleUI.RESET);
            }

            String slotInput = ConsoleUI.readLine("Choose time slot number (0 to cancel): ");
            if (slotInput == null || slotInput.trim().isEmpty() || "0".equals(slotInput.trim())) {
                ConsoleUI.printInfo("Appointment booking was cancelled by user.");
                return;
            }

            int slotNum = Integer.parseInt(slotInput.trim());
            if (slotNum < 1 || slotNum > displaySlots.size()) {
                ConsoleUI.printError("Invalid slot number.");
                return;
            }

            String selectedTime = displaySlots.get(slotNum - 1);
            appointmentService.bookAppointment(patient, schedule, selectedTime);
        } catch (NumberFormatException e) {
            ConsoleUI.printError("Invalid number entered.");
        }
    }

    private static void viewMyBookingHistory(AppointmentService service, Patient patient) {
        LinkedListImpl<Booking> myBookings = new LinkedListImpl<>();
        for (Booking b : service.getBookingHistory()) {
            if (b.getPatient().getId().equalsIgnoreCase(patient.getId())) {
                myBookings.add(b);
            }
        }

        if (myBookings.isEmpty()) {
            ConsoleUI.printInfo("You have no booking history.");
            return;
        }

        displayBookingTable(myBookings, "MY BOOKING HISTORY");
    }

    private static void cancelAppointmentFlow(AppointmentService service, Patient patient) {
        viewMyBookingHistory(service, patient);
        String id = ConsoleUI.readLine("Enter Booking ID to cancel (or blank to abort): ");
        if (id.isBlank()) {
            ConsoleUI.printInfo("Cancellation was aborted by user.");
            return;
        }
        service.cancelAppointmentById(id);
    }

    private static void requestRescheduleFlow(DB db, AppointmentService service, Patient patient) {
        viewMyBookingHistory(service, patient);
        String id = ConsoleUI.readLine("Enter Booking ID to reschedule (or blank to abort): ");
        if (id.isBlank()) {
            ConsoleUI.printInfo("Reschedule was aborted by user.");
            return;
        }

        viewAllSchedulesTable(db.getSchedules());

        String input = ConsoleUI.readLine("Enter row number to select (0 to cancel): ");
        if (input == null || input.trim().isEmpty() || "0".equals(input.trim())) {
            ConsoleUI.printInfo("Reschedule was cancelled by user.");
            return;
        }

        try {
            int row = Integer.parseInt(input.trim());
            if (row < 1 || row > db.getSchedules().size()) {
                ConsoleUI.printError("Invalid row number.");
                return;
            }
            Schedule newSchedule = db.getSchedules().get(row - 1);

            LinkedListImpl<String> allSlots = newSchedule.getAllPossibleSlots();
            if (allSlots.isEmpty()) {
                ConsoleUI.printWarning("This schedule has no defined time slots.");
                return;
            }

            System.out.println("\n" + ConsoleUI.CYAN + "All Possible Time Slots (available or requested):" + ConsoleUI.RESET);
            for (int i = 0; i < allSlots.size(); i++) {
                boolean available = newSchedule.getAvailableSlots().contains(allSlots.get(i));
                String marker = available ? ConsoleUI.GREEN + "[Available]" : ConsoleUI.YELLOW + "[Requested]";
                System.out.println(ConsoleUI.CYAN + (i + 1) + ". " + allSlots.get(i) + " " + marker + ConsoleUI.RESET);
            }

            String slotInput = ConsoleUI.readLine("Choose time slot number (0 to cancel): ");
            if (slotInput == null || slotInput.trim().isEmpty() || "0".equals(slotInput.trim())) {
                ConsoleUI.printInfo("Reschedule was cancelled by user.");
                return;
            }

            int slotNum = Integer.parseInt(slotInput.trim());
            if (slotNum < 1 || slotNum > allSlots.size()) {
                ConsoleUI.printError("Invalid slot number.");
                return;
            }

            String selectedSlot = allSlots.get(slotNum - 1);
            service.requestReschedule(id, newSchedule.getId(), selectedSlot);
        } catch (NumberFormatException e) {
            ConsoleUI.printError("Invalid number entered.");
        }
    }

    private static void handleDoctorLogin(AppointmentService appointmentService, AuthService authService) {
        String username = ConsoleUI.readLine("Enter Doctor username: ");
        String password = ConsoleUI.readLine("Enter password: ");

        Doctor doctor = authService.loginDoctor(username, password);
        if (doctor == null) {
            ConsoleUI.printError("Invalid doctor credentials.");
            ConsoleUI.pause();
            return;
        }
        ConsoleUI.printSuccess("Welcome, " + formatDoctorName(doctor) + "!");
        doctorMenu(appointmentService, doctor);
    }

    private static void doctorMenu(AppointmentService appointmentService, Doctor loggedInDoctor) {
        boolean back = false;
        while (!back) {
            ConsoleUI.printHeader("DOCTOR PORTAL - " + formatDoctorName(loggedInDoctor));
            MenuRenderer.printOption(1, "View All Appointments (Confirmed + Waiting)");
            MenuRenderer.printOption(2, "View Confirmed Appointments Only");
            MenuRenderer.printOption(3, "View Waiting List Only");
            MenuRenderer.printOption(4, "Back to Main Menu");

            int choice = ConsoleUI.readInt("Choose option: ");

            switch (choice) {
                case 1:
                    LinkedListImpl<Booking> allBookings = filterBookingsByDoctor(appointmentService.getBookingHistory(), loggedInDoctor);
                    displayBookingTable(allBookings, "ALL APPOINTMENTS FOR " + formatDoctorName(loggedInDoctor));
                    break;
                case 2:
                        LinkedListImpl<Booking> confirmed = filterBookingsByDoctorAndStatus(appointmentService.getBookingHistory(),
                            loggedInDoctor, "CONFIRMED");
                    displayBookingTable(confirmed, "CONFIRMED APPOINTMENTS FOR " + formatDoctorName(loggedInDoctor));
                    break;
                case 3:
                        LinkedListImpl<Booking> waiting = filterBookingsByDoctorAndStatus(appointmentService.getBookingHistory(),
                            loggedInDoctor, "WAITING");
                    displayBookingTable(waiting, "WAITING LIST FOR " + formatDoctorName(loggedInDoctor));
                    break;
                case 4:
                    back = true;
                    break;
                default:
                    ConsoleUI.printError("Invalid option.");
            }
            if (!back) ConsoleUI.pause();
        }
    }

    private static LinkedListImpl<Booking> filterBookingsByDoctor(LinkedListImpl<Booking> bookings, Doctor doctor) {
        LinkedListImpl<Booking> filtered = new LinkedListImpl<>();
        for (Booking b : bookings) {
            if (b.getDoctor().getId().equals(doctor.getId())) {
                filtered.add(b);
            }
        }
        return filtered;
    }

    private static LinkedListImpl<Booking> filterBookingsByDoctorAndStatus(LinkedListImpl<Booking> bookings, Doctor doctor, String status) {
        LinkedListImpl<Booking> filtered = new LinkedListImpl<>();
        for (Booking b : bookings) {
            if (b.getDoctor().getId().equals(doctor.getId()) && 
                status.equalsIgnoreCase(b.getStatus())) {
                filtered.add(b);
            }
        }
        return filtered;
    }

    private static void handleAdminLogin(DB db, SortingService sortingService, AppointmentService appointmentService,
                                         AuthService authService, ReportService reportService, Dijkstra dijkstra,
                                         BellmanFord bellmanFord,
                                         PatientService patientService, DoctorService doctorService,
                                         ScheduleService scheduleService) {
        String username = ConsoleUI.readLine("Enter Admin username: ");
        String password = ConsoleUI.readLine("Enter Admin password: ");

        if (!authService.loginAdmin(username, password)) {
            ConsoleUI.printError("Invalid admin credentials.");
            ConsoleUI.pause();
            return;
        }
        ConsoleUI.printSuccess("Admin login successful!");
        adminMenu(db, sortingService, appointmentService, reportService, dijkstra, bellmanFord,
                patientService, doctorService, scheduleService);
    }

    private static void adminMenu(DB db, SortingService sortingService, AppointmentService appointmentService,
                                  ReportService reportService, Dijkstra dijkstra, BellmanFord bellmanFord,
                                  PatientService patientService, DoctorService doctorService,
                                  ScheduleService scheduleService) {
        boolean back = false;
        while (!back) {
            ConsoleUI.printHeader("ADMIN DASHBOARD");
            MenuRenderer.printOption(1, "View All Patients");
            MenuRenderer.printOption(2, "Sort Patients by Age");
            MenuRenderer.printOption(3, "View All Schedules");
            MenuRenderer.printOption(4, "View Confirmed Appointments");
            MenuRenderer.printOption(5, "View Pending Queue");
            MenuRenderer.printOption(6, "View Full Booking History");
            MenuRenderer.printOption(7, "Cancel Appointment by ID");
            MenuRenderer.printOption(8, "Daily Appointment Report (Today)");
            MenuRenderer.printOption(9, "Home Visit Shortest-Path Demo");
            MenuRenderer.printOption(10, "Register New Patient");
            MenuRenderer.printOption(11, "Register New Doctor");
            MenuRenderer.printOption(12, "Create New Schedule");
            MenuRenderer.printOption(13, "Back to Main Menu");

            int choice = ConsoleUI.readInt("Choose option: ");

            switch (choice) {
                case 1:
                    showPatients(db.getPatientStack());
                    break;
                case 2:
                    System.out.println("\nChoose sorting algorithm:");
                    MenuRenderer.printOption(1, "Bubble Sort");
                    MenuRenderer.printOption(2, "Merge Sort");
                    int sortChoice = ConsoleUI.readInt("Enter choice: ");
                    LinkedListImpl<Patient> patientsForSorting = stackToList(db.getPatientStack());
                    LinkedListImpl<Patient> sorted;
                    if (sortChoice == 1) {
                        System.out.println("\nChoose order:");
                        MenuRenderer.printOption(1, "Ascending (youngest first)");
                        MenuRenderer.printOption(2, "Descending (oldest first)");
                        int orderChoice = ConsoleUI.readInt("Enter choice: ");
                        boolean ascending = orderChoice == 1;
                        sorted = sortingService.bubbleSortByAge(patientsForSorting, ascending);
                    } else {
                        sorted = sortingService.mergeSortByAge(patientsForSorting);
                    }
                    ConsoleUI.printHeader("PATIENTS SORTED BY AGE");
                    showPatients(sorted);
                    break;
                case 3:
                    viewAllSchedulesTable(db.getSchedules());
                    break;
                case 4:
                    LinkedListImpl<Booking> confirmed = new LinkedListImpl<>();
                    for (Booking b : appointmentService.getBookingHistory()) {
                        if ("CONFIRMED".equalsIgnoreCase(b.getStatus())) {
                            confirmed.add(b);
                        }
                    }
                    displayBookingTable(confirmed, "CONFIRMED APPOINTMENTS");
                    break;
                case 5:
                    LinkedListImpl<Booking> waiting = new LinkedListImpl<>();
                    for (Booking b : appointmentService.getBookingHistory()) {
                        if ("WAITING".equalsIgnoreCase(b.getStatus())) {
                            waiting.add(b);
                        }
                    }
                    displayBookingTable(waiting, "PENDING QUEUE (WAITING LIST)");
                    break;
                case 6:
                    displayBookingTable(appointmentService.getBookingHistory(), "FULL BOOKING HISTORY");
                    break;
                case 7:
                    displayBookingTable(appointmentService.getBookingHistory(), "FULL BOOKING HISTORY");
                    String cancelId = ConsoleUI.readLine("Enter Booking ID to cancel: ").trim();
                    if (!cancelId.isBlank()) appointmentService.cancelAppointmentById(cancelId);
                    break;
                case 8:
                    LocalDate today = LocalDate.now();
                    reportService.printDailyAppointmentReport(today, appointmentService.getBookingHistory());
                    break;
                case 9:
                    shortestPathDemo(dijkstra, bellmanFord);
                    break;
                case 10:
                    patientService.registerPatientCLI();
                    break;
                case 11:
                    doctorService.registerDoctorCLI();
                    break;
                case 12:
                    scheduleService.createScheduleCLI();
                    break;
                case 13:
                    back = true;
                    break;
                default:
                    ConsoleUI.printError("Invalid option.");
            }
            if (!back) ConsoleUI.pause();
        }
    }

    // convert stack to list and keep original order
    private static LinkedListImpl<Patient> stackToList(LinkedStack<Patient> stack) {
        LinkedStack<Patient> temp = new LinkedStack<>(stack.size());
        LinkedListImpl<Patient> list = new LinkedListImpl<>();
        
        while (!stack.isEmpty()) {
            Patient p = stack.pop();
            list.add(p);
            temp.push(p);
        }

        // restore original stack
        while (!temp.isEmpty()) {
            stack.push(temp.pop());
        }

        return list;
    }

    // display stack without changing final stack order
    private static void showPatients(LinkedStack<Patient> patientStack) {
        if (patientStack.isEmpty()) {
            ConsoleUI.printWarning("No patients registered.");
            return;
        }

        ConsoleUI.printHeader("REGISTERED PATIENTS (Newest to Oldest)");

        int[] widths = {10, 28, 8, 18, 25};
        String[] headers = {"ID", "Name", "Age", "Mobile", "Email"};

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

        LinkedStack<Patient> tempStack = new LinkedStack<>(patientStack.size());
        int rowIndex = 0;

        while (!patientStack.isEmpty()) {
            Patient p = patientStack.pop();
            String bg = (rowIndex % 2 == 0) ? ConsoleUI.RESET : "\u001B[48;5;237m";
            rowIndex++;

            System.out.print(bg + "│" + ConsoleUI.RESET);
            System.out.printf(" %-" + (widths[0] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getId());
            System.out.printf(" %-" + (widths[1] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getName());
            System.out.printf(" %-" + (widths[2] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getAge());
            System.out.printf(" %-" + (widths[3] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getMobileNo());
            System.out.printf(" %-" + (widths[4] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getEmailID());
            System.out.println();

            tempStack.push(p);
        }

        // restore original stack
        while (!tempStack.isEmpty()) {
            patientStack.push(tempStack.pop());
        }

        System.out.print(ConsoleUI.BLUE + "└");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┴" : "┘");
        }
        System.out.println(ConsoleUI.RESET);
    }

    private static void showPatients(LinkedListImpl<Patient> patients) {
        if (patients.isEmpty()) {
            ConsoleUI.printWarning("No patients registered.");
            return;
        }

        ConsoleUI.printHeader("REGISTERED PATIENTS");

        int[] widths = {10, 28, 8, 18, 25};
        String[] headers = {"ID", "Name", "Age", "Mobile", "Email"};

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

        for (int i = 0; i < patients.size(); i++) {
            Patient p = patients.get(i);
            String bg = (i % 2 == 0) ? ConsoleUI.RESET : "\u001B[48;5;237m";

            System.out.print(bg + "│" + ConsoleUI.RESET);
            System.out.printf(" %-" + (widths[0] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getId());
            System.out.printf(" %-" + (widths[1] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getName());
            System.out.printf(" %-" + (widths[2] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getAge());
            System.out.printf(" %-" + (widths[3] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getMobileNo());
            System.out.printf(" %-" + (widths[4] - 2) + "s " + bg + "│" + ConsoleUI.RESET, p.getEmailID());
            System.out.println();
        }

        System.out.print(ConsoleUI.BLUE + "└");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┴" : "┘");
        }
        System.out.println(ConsoleUI.RESET);
    }

    private static void displayBookingTable(LinkedListImpl<Booking> bookings, String title) {
        if (bookings.isEmpty()) {
            ConsoleUI.printHeader(title);
            ConsoleUI.printInfo("No records found.");
            return;
        }

        ConsoleUI.printHeader(title);

        int[] widths = {14, 16, 28, 28, 14, 16, 34};
        String[] headers = {"Booking ID", "Date", "Patient", "Doctor", "Time", "Status", "Feedback"};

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
            String feedback = (b.getFeedback() == null || b.getFeedback().isBlank()) ? "-" : b.getFeedback();
            if (feedback.length() > widths[6] - 2) {
                feedback = feedback.substring(0, widths[6] - 5) + "...";
            }
            System.out.printf(" %-" + (widths[6] - 2) + "s " + bg + "│" + ConsoleUI.RESET, feedback);
            System.out.println();
        }

        System.out.print(ConsoleUI.BLUE + "└");
        for (int i = 0; i < widths.length; i++) {
            System.out.print("─".repeat(widths[i]));
            System.out.print(i < widths.length - 1 ? "┴" : "┘");
        }
        System.out.println(ConsoleUI.RESET);
    }

    private static void shortestPathDemo(Dijkstra dijkstra, BellmanFord bellmanFord) {
        ConsoleUI.printHeader("HOME VISIT ROUTE OPTIMIZATION DEMO");

        System.out.println(ConsoleUI.CYAN + "\nGraph Modeling:");
        System.out.println("• Nodes: Hospital and patient locations (P1, P2, P3)");
        System.out.println("• Edges: Road distances (km) between locations");
        System.out.println("• Goal: Find shortest path from Hospital to all patients\n" + ConsoleUI.RESET);

        Graph g = new Graph();
        g.addNode("Hospital");
        g.addNode("P1");
        g.addNode("P2");
        g.addNode("P3");

        g.addEdge("Hospital", "P1", 5);
        g.addEdge("Hospital", "P2", 10);
        g.addEdge("P1", "P2", 3);
        g.addEdge("P2", "P3", 2);
        g.addEdge("P1", "P3", 9);

        String source = "Hospital";
        System.out.println(ConsoleUI.YELLOW + "Sample Graph:");
        System.out.println("Hospital --5--> P1");
        System.out.println("Hospital --10-> P2");
        System.out.println("P1 --3--> P2");
        System.out.println("P2 --2--> P3");
        System.out.println("P1 --9--> P3\n" + ConsoleUI.RESET);

        ConsoleUI.printHeader("DIJKSTRA'S ALGORITHM");
        System.out.println(ConsoleUI.CYAN + "- Greedy algorithm for non-negative weights");
        System.out.println("- Time Complexity: O((V + E) log V)");
        System.out.println("- Space Complexity: O(V)\n" + ConsoleUI.RESET);

        Map<String, Integer> dijkstraResult = dijkstra.shortestPathWithSteps(g, source);

        ConsoleUI.printHeader("BELLMAN-FORD ALGORITHM");
        System.out.println(ConsoleUI.CYAN + "- Handles negative weights (no negative cycles)");
        System.out.println("- Time Complexity: O(V * E)");
        System.out.println("- Space Complexity: O(V)\n" + ConsoleUI.RESET);

        Map<String, Integer> bellmanFordResult = bellmanFord.shortestPathWithSteps(g, source);

        ConsoleUI.printHeader("ALGORITHM COMPARISON & CONCLUSION");
        System.out.println(ConsoleUI.GREEN + "\nResults Match: " + 
            dijkstraResult.equals(bellmanFordResult) + ConsoleUI.RESET);
        System.out.println("\nFor healthcare routing (non-negative distances):");
        System.out.println("• Dijkstra is more efficient (O((V+E) log V))");
        System.out.println("• Bellman-Ford is safer if negative weights ever introduced");
        System.out.println("\nRecommendation: Use Dijkstra for home visit routing.");
    }
}