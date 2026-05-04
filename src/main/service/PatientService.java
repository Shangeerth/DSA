package service;

import app.ConsoleUI;
import ds.LinkedListImpl;
import ds.LinkedStack;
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
        if (id.isBlank()) {
            ConsoleUI.printError("Patient ID cannot be empty.");
            return;
        }
        if (db.findPatientById(id) != null) {
            ConsoleUI.printError("Patient ID already exists. Use a unique ID.");
            return;
        }

        String name = ConsoleUI.readLine("Name: ");
        int age = ConsoleUI.readInt("Age: ");
        String mobileNo = ConsoleUI.readLine("Mobile Number: ");
        if (!isValidMobileFormat(mobileNo)) {
            ConsoleUI.printError("Invalid mobile format. Must be at least 7 digits.");
            return;
        }
        String emailID = ConsoleUI.readLine("Email: ");
        if (!isValidEmailFormat(emailID)) {
            ConsoleUI.printError("Invalid email format. Must be in format: user@domain.com");
            return;
        }
        if (isDuplicateEmail(emailID)) {
            ConsoleUI.printError("Email already exists. Use a unique email.");
            return;
        }
        String password = ConsoleUI.readLine("Password: ");
        String city = ConsoleUI.readLine("City: ");

        LinkedListImpl<MedicalHistory> history = new LinkedListImpl<>();
        int n = ConsoleUI.readInt("Number of medical history records: ");
        for (int i = 0; i < n; i++) {
            ConsoleUI.printInfo("Record " + (i + 1) + ":");
            String condition = ConsoleUI.readLine("  Condition: ");
            String date = ConsoleUI.readLine("  Diagnosis date (YYYY-MM-DD): ");
            String treatment = ConsoleUI.readLine("  Treatment: ");
            history.add(new MedicalHistory(condition, date, treatment));
        }

        Patient p = new Patient(id, name, age, mobileNo, emailID, city, password, history);
        db.addPatient(p); // latest entry is at the top

        ConsoleUI.printSuccess("Patient registered successfully!");
        ConsoleUI.printInfo("Added: " + p.getName() + " (ID: " + p.getId() + ")");
    }

    // debug helper
    public void listAllPatients() {
        ConsoleUI.printWarning("Direct patient list access is not supported. Use Admin > View All Patients.");
    }

    private boolean isValidMobileFormat(String mobile) {
        return mobile.matches(".*\\d.*") && mobile.length() >= 7;
    }

    private boolean isValidEmailFormat(String email) {
        return email.matches(".*@.*\\.com$");
    }

    private boolean isDuplicateEmail(String email) {
        LinkedStack<Patient> patientStack = db.getPatientStack();
        LinkedStack<Patient> tempStack = new LinkedStack<>(patientStack.size());
        boolean found = false;

        while (!patientStack.isEmpty()) {
            Patient current = patientStack.pop();
            if (current.getEmailID().equalsIgnoreCase(email)) {
                found = true;
            }
            tempStack.push(current);
        }

        while (!tempStack.isEmpty()) {
            patientStack.push(tempStack.pop());
        }

        return found;
    }
}