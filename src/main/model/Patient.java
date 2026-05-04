package model;

import ds.LinkedListImpl;

public class Patient extends Person {

    private int age;
    private String city;
    private String password;
    private LinkedListImpl<MedicalHistory> medicalHistory;

    // full constructor
    public Patient(String id, String name, int age,
                   String mobileNo, String emailID, String city,
                   String password, LinkedListImpl<MedicalHistory> medicalHistory) {
        super(id, name, mobileNo, emailID);
        this.age = age;
        this.city = (city != null && !city.trim().isEmpty()) ? city : "Not specified";
        this.password = password;
        this.medicalHistory = (medicalHistory != null) ? medicalHistory : new LinkedListImpl<>();
    }

    // without city
    public Patient(String id, String name, int age,
                   String mobileNo, String emailID,
                   String password, LinkedListImpl<MedicalHistory> medicalHistory) {
        this(id, name, age, mobileNo, emailID, "Not specified", password, medicalHistory);
    }

    // without medical history
    public Patient(String id, String name, int age,
                   String mobileNo, String emailID, String city,
                   String password) {
        this(id, name, age, mobileNo, emailID, city, password, new LinkedListImpl<>());
    }

    // minimal constructor
    public Patient(String id, String name, int age,
                   String mobileNo, String emailID,
                   String password) {
        this(id, name, age, mobileNo, emailID, "Not specified", password, new LinkedListImpl<>());
    }

    public String getPassword() {
        return password;
    }

    public int getAge() { return age; }

    public String getCity() { return city; }

    public LinkedListImpl<MedicalHistory> getMedicalHistory() {
        return medicalHistory;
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