package service;

import java.util.ArrayList;
import java.util.List;
import app.ConsoleUI;
import model.MedicalHistory;
import model.Patient;

public class PatientService {

    private final DB db;

    public PatientService(DB db) {
        this.db = db;
    }

    // register patient and push to stack
    public void registerPatientCLI() {
        ConsoleUI.printHeader("REGISTER NEW PATIENT");

        ConsoleUI.printInfo("Enter patient details:");
        String id = ConsoleUI.readLine("Patient ID: ");
        String name = ConsoleUI.readLine("Name: ");
        int age = ConsoleUI.readInt("Age: ");
        String mobileNo = ConsoleUI.readLine("Mobile Number: ");
        String emailID = ConsoleUI.readLine("Email: ");
        String city = ConsoleUI.readLine("City: ");

        List<MedicalHistory> history = new ArrayList<>();
        int n = ConsoleUI.readInt("Number of medical history records: ");
        for (int i = 0; i < n; i++) {
            ConsoleUI.printInfo("Record " + (i + 1) + ":");
            String condition = ConsoleUI.readLine("  Condition: ");
            String date = ConsoleUI.readLine("  Diagnosis date (YYYY-MM-DD): ");
            String treatment = ConsoleUI.readLine("  Treatment: ");
            history.add(new MedicalHistory(condition, date, treatment));
        }

        Patient p = new Patient(id, name, age, mobileNo, emailID, city, history);
        db.addPatient(p); // latest entry is at the top

        ConsoleUI.printSuccess("Patient registered successfully!");
        ConsoleUI.printInfo("Added: " + p.getName() + " (ID: " + p.getId() + ")");
    }

    // debug helper
    public void listAllPatients() {
        ConsoleUI.printWarning("Direct patient list access is not supported. Use Admin > View All Patients.");
    }
}