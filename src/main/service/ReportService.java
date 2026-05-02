package xyz.hnd.dsa.service;

import xyz.hnd.dsa.model.Booking;
import xyz.hnd.dsa.model.Doctor;
import xyz.hnd.dsa.model.Schedule;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    private DB db;

    public ReportService(DB db) {
        this.db = db;
    }

    // Simple daily appointment count per doctor
    public void printDailyAppointmentReport(LocalDate date, List<Booking> allBookings) {
        System.out.println("\n=== Daily Appointment Report for " + date + " ===");

        Map<String, Integer> countByDoctor = new HashMap<>();

        for (Booking b : allBookings) {
            if (b.getSchedule().getScheduleTime().toLocalDate().equals(date)
                    && "CONFIRMED".equalsIgnoreCase(b.getStatus())) {
                String docId = b.getDoctor().getId();
                countByDoctor.put(docId, countByDoctor.getOrDefault(docId, 0) + 1);
            }
        }

        if (countByDoctor.isEmpty()) {
            System.out.println("No confirmed appointments for this date.");
            return;
        }

        for (Map.Entry<String, Integer> entry : countByDoctor.entrySet()) {
            Doctor d = db.findDoctorById(entry.getKey());
            System.out.println(d.getName() + " (" + d.getSpecialization() + ") : "
                    + entry.getValue() + " appointments");
        }
    }

    public void printScheduleSummary() {
        System.out.println("\n=== Schedule Summary ===");
        for (Schedule s : db.getSchedules()) {
            System.out.println(s);
        }
    }
}
