package xyz.hnd.dsa.service;

import xyz.hnd.dsa.model.Doctor;
import xyz.hnd.dsa.model.Schedule;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.UUID;

public class ScheduleService {

    private DB db;
    private Scanner sc = new Scanner(System.in);

    public ScheduleService(DB db) {
        this.db = db;
    }

    public void createScheduleCLI() {
        System.out.println("\n--- Create Doctor Schedule ---");
        for (Doctor d : db.getDoctors()) {
            System.out.println(d.getId() + " - " + d.getName() + " (" + d.getSpecialization() + ")");
        }
        System.out.print("Enter Doctor ID: ");
        String docId = sc.nextLine().trim();
        Doctor doctor = db.findDoctorById(docId);
        if (doctor == null) {
            System.out.println("Invalid doctor ID.");
            return;
        }

        System.out.print("Enter schedule date and time (yyyy-MM-dd HH:mm): ");
        String dt = sc.nextLine().trim() + ":00";
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime scheduleTime;
        try {
            scheduleTime = LocalDateTime.parse(dt, dtf);
        } catch (Exception e) {
            System.out.println("Invalid date/time format.");
            return;
        }

        System.out.print("Enter max number of patients (will generate 10-min slots): ");
        int max = 0;
        while (max <= 0) {
            try {
                max = Integer.parseInt(sc.nextLine().trim());
                if (max <= 0) System.out.print("Please enter a positive number: ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid number. Try again: ");
            }
        }

        String scheduleId = UUID.randomUUID().toString().substring(0, 8); // Short ID for demo
        Schedule s = new Schedule(scheduleId, scheduleTime, doctor, max);
        s.generateSlots(); // Auto-generate 10-min slots: e.g., 09:00, 09:10, ...
        db.getSchedules().add(s);
        System.out.println("Schedule created successfully:");
        System.out.println(s);
    }
}