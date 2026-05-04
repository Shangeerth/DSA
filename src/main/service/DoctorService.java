package service;

import java.time.LocalTime;
import java.util.Scanner;

import ds.LinkedListImpl;
import model.Doctor;

public class DoctorService {

    private final DB db;
    private final Scanner sc = new Scanner(System.in);

    public DoctorService(DB db) {
        this.db = db;
    }

    // register a new doctor
    public void registerDoctorCLI() {
        System.out.println("\n=== Doctor Registration ===");

        System.out.print("Enter Doctor ID: ");
        String id = sc.nextLine().trim();
        if (id.isBlank()) {
            System.out.println("Doctor ID cannot be empty.");
            return;
        }
        if (db.findDoctorById(id) != null) {
            System.out.println("Doctor ID already exists. Use a unique ID.");
            return;
        }

        System.out.print("Enter Doctor Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Specialization: ");
        String specialization = sc.nextLine().trim();

        System.out.print("Enter Consultation Fee (Rs.): ");
        double fee = Double.parseDouble(sc.nextLine().trim());

        System.out.print("Enter Mobile Number: ");
        String mobileNo = sc.nextLine().trim();
        if (!isValidMobileFormat(mobileNo)) {
            System.out.println("Invalid mobile format. Must be at least 7 digits.");
            return;
        }

        System.out.print("Enter Email ID: ");
        String emailID = sc.nextLine().trim();
        if (!isValidEmailFormat(emailID)) {
            System.out.println("Invalid email format. Must contain @ and a domain.");
            return;
        }

        System.out.print("Enter login username: ");
        String username = sc.nextLine().trim();
        if (isDuplicateUsername(username)) {
            System.out.println("Username already exists. Choose a unique username.");
            return;
        }

        System.out.print("Enter login password: ");
        String password = sc.nextLine().trim();

        LinkedListImpl<LocalTime> slots = new LinkedListImpl<>();
        System.out.print("How many available time slots? ");
        int n = Integer.parseInt(sc.nextLine().trim());
        for (int i = 0; i < n; i++) {
            System.out.print("Enter time slot " + (i + 1) + " (HH:MM): ");
            String ts = sc.nextLine().trim();
            String[] parts = ts.split(":");
            int h = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);
            slots.add(LocalTime.of(h, m));
        }

        Doctor d = new Doctor(id, name, specialization, slots, fee, mobileNo, emailID, username, password);

        db.getDoctors().add(d);
        System.out.println("Doctor registered successfully: " + d);
    }

    public void listAllDoctors() {
        System.out.println("\n--- All Registered Doctors ---");
        LinkedListImpl<Doctor> doctors = db.getDoctors();
        if (doctors.isEmpty()) {
            System.out.println("No doctors registered yet.");
            return;
        }
        for (Doctor d : doctors) {
            System.out.println(d);
        }
    }

    public void searchBySpecialization(String specialization) {
        System.out.println("\nDoctors with specialization: " + specialization);
        LinkedListImpl<Doctor> doctors = db.getDoctors();
        boolean found = false;
        for (Doctor d : doctors) {
            if (d.getSpecialization().equalsIgnoreCase(specialization)) {
                System.out.println(d);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No doctors found for this specialization.");
        }
    }

    private boolean isValidMobileFormat(String mobile) {
        return mobile.matches(".*\\d.*") && mobile.length() >= 7;
    }

    private boolean isValidEmailFormat(String email) {
        return email.contains("@") && email.contains(".");
    }

    private boolean isDuplicateUsername(String username) {
        for (Doctor d : db.getDoctors()) {
            if (d.getUserName().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }
}