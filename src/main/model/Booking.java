package model;

public class Booking {

    private final String bookingID;
    private final Patient patient;
    private final Doctor doctor;
    private Schedule schedule;
    private String timeSlot;
    private String status; // CONFIRMED, WAITING, CANCELLED
    private String feedback;
    private long timestamp; 

    public Booking(String bookingID, Patient patient, Doctor doctor,
                   Schedule schedule, String timeSlot, String status) {
        this.bookingID = bookingID;
        this.patient = patient;
        this.doctor = doctor;
        this.schedule = schedule;
        this.timeSlot = timeSlot;
        this.status = status;
        this.feedback = null;
        this.timestamp = System.currentTimeMillis();
    }

    public String getBookingID() { return bookingID; }

    public Patient getPatient() { return patient; }

    public Doctor getDoctor() { return doctor; }

    public Schedule getSchedule() { return schedule; }

    public String getTimeSlot() { return timeSlot; }

    public String getStatus() { return status; }

    public String getFeedback() { return feedback; }

    public long getTimestamp() { return timestamp; }

    public void setStatus(String status) { this.status = status; }

    public void setFeedback(String feedback) { this.feedback = feedback; }

    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public void setSchedule(Schedule schedule) { this.schedule = schedule; }

    @Override
    public String toString() {
        return "Booking{id='" + bookingID + "', patient=" + patient.getName() +
               ", doctor=" + doctor.getName() +
               ", timeSlot='" + timeSlot + "', status='" + status +
               (feedback != null && !feedback.isBlank() ? "', feedback='" + feedback + "'" : "") + "}";
    }
}