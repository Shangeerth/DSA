package model;

import java.time.LocalDateTime;

import ds.LinkedListImpl;

public class Schedule {

    private final String id;
    private final LocalDateTime scheduleTime; // Session start time
    private final Doctor doctor;
    private final int maxPatients;
    private final LinkedListImpl<String> availableSlots; // Currently available slots

    public Schedule(String id, LocalDateTime scheduleTime, Doctor doctor, int maxPatients) {
        this.id = id;
        this.scheduleTime = scheduleTime;
        this.doctor = doctor;
        this.maxPatients = maxPatients;
        this.availableSlots = new LinkedListImpl<>();
    }

    // Generate 10-min slots starting from scheduleTime, up to maxPatients
    public void generateSlots() {
        availableSlots.clear();
        LocalDateTime slotTime = scheduleTime;
        for (int i = 0; i < maxPatients; i++) {
            availableSlots.add(slotTime.toLocalTime().toString()); // Format: "HH:mm"
            slotTime = slotTime.plusMinutes(10);
        }
    }

    // Returns all original possible slots (even if currently booked)
    public LinkedListImpl<String> getAllPossibleSlots() {
        LinkedListImpl<String> all = new LinkedListImpl<>();
        LocalDateTime slotTime = scheduleTime;
        for (int i = 0; i < maxPatients; i++) {
            all.add(slotTime.toLocalTime().toString());
            slotTime = slotTime.plusMinutes(10);
        }
        return all;
    }

    public String getId() { return id; }

    public LocalDateTime getScheduleTime() { return scheduleTime; }

    public Doctor getDoctor() { return doctor; }

    public int getMaxPatients() { return maxPatients; }

    public LinkedListImpl<String> getAvailableSlots() { return availableSlots; }

    public boolean removeSlot(String timeSlot) {
        return availableSlots.remove(timeSlot);
    }

    public void addSlot(String timeSlot) {
        if (!availableSlots.contains(timeSlot)) {
            availableSlots.add(timeSlot);
            availableSlots.sort(String::compareTo);
        }
    }

    @Override
    public String toString() {
        return "Schedule{id='" + id + "', time=" + scheduleTime +
               ", doctor=" + doctor.getName() +
               ", maxPatients=" + maxPatients +
               ", availableSlots=" + availableSlots + "}";
    }
}