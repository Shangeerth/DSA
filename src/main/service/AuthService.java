package xyz.hnd.dsa.service;

import xyz.hnd.dsa.ds.ArrayStack;
import xyz.hnd.dsa.model.Doctor;
import xyz.hnd.dsa.model.Patient;

public class AuthService {

    private DB db;

    // default admin account
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    public AuthService(DB db) {
        this.db = db;
    }

    public Patient loginPatient(String id, String email) {
        ArrayStack<Patient> patientStack = db.getPatientStack();
        ArrayStack<Patient> tempStack = new ArrayStack<>(patientStack.size());
        Patient found = null;

        // check all patients in stack
        while (!patientStack.isEmpty()) {
            Patient current = patientStack.pop();
            if (current.getId().equalsIgnoreCase(id)
                    && current.getEmailID().equalsIgnoreCase(email)) {
                found = current;
            }
            tempStack.push(current);
        }

        // restore original stack order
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