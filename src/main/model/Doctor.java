package model;

import java.time.LocalTime;

import ds.LinkedListImpl;

public class Doctor extends Person {

    private final String specialization;
    private final LinkedListImpl<LocalTime> availableTimeSlots;
    private final double feePerConsultation;
    private final String userName;
    private final String password;

    public Doctor(String id, String name, String specialization,
                  LinkedListImpl<LocalTime> availableTimeSlots,
                  double feePerConsultation,
                  String mobileNo, String emailID,
                  String userName, String password) {
        super(id, name, mobileNo, emailID);
        this.specialization = specialization;
        this.availableTimeSlots = availableTimeSlots;
        this.feePerConsultation = feePerConsultation;
        this.userName = userName;
        this.password = password;
    }

    public String getSpecialization() { return specialization; }

    public LinkedListImpl<LocalTime> getAvailableTimeSlots() { return availableTimeSlots; }

    public double getFeePerConsultation() { return feePerConsultation; }

    public String getUserName() { return userName; }

    public String getPassword() { return password; }

    @Override
    public String getRole() {
        return "Doctor";
    }

    @Override
    public String toString() {
        return super.toString().replace("Person", getRole()) +
               ", specialization='" + specialization +
               "', fee=" + feePerConsultation +
               ", timeSlots=" + availableTimeSlots.size() + " slots";
    }
}