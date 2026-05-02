package xyz.hnd.dsa.service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import xyz.hnd.dsa.model.Doctor;

public class DoctorService {

    private DB db;
    private Scanner sc = new Scanner(System.in);

    public DoctorService(DB db) {
        this.db = db;
    }

    // register a new doctor
    public void registerDoctorCLI() {
        System.out.println("\n=== Doctor Registration ===");

        System.out.print("Enter Doctor ID: ");
        String id = sc.nextLine().trim();

        System.out.print("Enter Doctor Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Specialization: ");
        String specialization = sc.nextLine().trim();

        System.out.print("Enter Consultation Fee (Rs.): ");
        double fee = Double.parseDouble(sc.nextLine().trim());

        System.out.print("Enter Mobile Number: ");
        String mobileNo = sc.nextLine().trim();

        System.out.print("Enter Email ID: ");
        String emailID = sc.nextLine().trim();

        System.out.print("Enter login username: ");
        String username = sc.nextLine().trim();

        System.out.print("Enter login password: ");
        String password = sc.nextLine().trim();

        List<LocalTime> slots = new ArrayList<>();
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
        List<Doctor> doctors = db.getDoctors();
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
        List<Doctor> doctors = db.getDoctors();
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
}