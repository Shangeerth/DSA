package xyz.hnd.dsa.ds;

import xyz.hnd.dsa.model.Patient;

public interface PatientListADT {

    // Store patients from oldest to newest.
    void addPatient(Patient patient);

    // Get newest patient without removing; null if none.
    Patient getNewest();

    // Remove and return newest patient; null if none.
    Patient removeNewest();

    // Total number of patients.
    int size();

    // Iterate newest to oldest (for management view).
    Iterable<Patient> newestToOldest();
}
