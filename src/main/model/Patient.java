package xyz.hnd.dsa.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Patient extends Person {

    private int age;
    private String city;
    private List<MedicalHistory> medicalHistory;

    // full constructor
    public Patient(String id, String name, int age,
                   String mobileNo, String emailID, String city,
                   List<MedicalHistory> medicalHistory) {
        super(id, name, mobileNo, emailID);
        this.age = age;
        this.city = (city != null && !city.trim().isEmpty()) ? city : "Not specified";
        this.medicalHistory = (medicalHistory != null) ? 
                new ArrayList<>(medicalHistory) : new ArrayList<>();
    }

    // without city
    public Patient(String id, String name, int age,
                   String mobileNo, String emailID,
                   List<MedicalHistory> medicalHistory) {
        this(id, name, age, mobileNo, emailID, "Not specified", medicalHistory);
    }

    // without medical history
    public Patient(String id, String name, int age,
                   String mobileNo, String emailID, String city) {
        this(id, name, age, mobileNo, emailID, city, new ArrayList<>());
    }

    // minimal constructor
    public Patient(String id, String name, int age,
                   String mobileNo, String emailID) {
        this(id, name, age, mobileNo, emailID, "Not specified", new ArrayList<>());
    }

    public int getAge() { return age; }

    public String getCity() { return city; }

    public List<MedicalHistory> getMedicalHistory() { 
        return Collections.unmodifiableList(medicalHistory); 
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    @Override
    public String toString() {
        return super.toString().replace("Person", getRole()) +
               ", age=" + age +
               ", city='" + city + "'" +
               ", medicalHistory=" + medicalHistory.size() + " record(s)";
    }
}