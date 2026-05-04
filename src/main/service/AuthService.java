package service;

import ds.LinkedStack;
import model.Doctor;
import model.Patient;

public class AuthService {

    private final DB db;

    // default admin account
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    public AuthService(DB db) {
        this.db = db;
    }

    public Patient loginPatient(String email, String password) {
        LinkedStack<Patient> patientStack = db.getPatientStack();
        
        // Get initial stack size before any operations
        int stackSize = patientStack.size();
        LinkedStack<Patient> tempStack = new LinkedStack<>(stackSize);
        Patient found = null;

        // check all patients in stack
        while (!patientStack.isEmpty()) {
            Patient current = patientStack.pop();
            if (current.getEmailID().equalsIgnoreCase(email)
                    && current.getPassword().equals(password)) {
                found = current;
            }
            tempStack.push(current);
        }

        // restore original stack order - push back in correct order
        while (!tempStack.isEmpty()) {
            patientStack.push(tempStack.pop());
        }

        return found;
    }

    public Doctor loginDoctor(String username, String password) {
        for (Doctor d : db.getDoctors()) {
            if (d.getUserName().equalsIgnoreCase(username)
                    && d.getPassword().equals(password)) {
                return d;
            }
        }
        return null;
    }

    public boolean loginAdmin(String username, String password) {
        return ADMIN_USER.equalsIgnoreCase(username)
                && ADMIN_PASS.equals(password);
    }
}