package xyz.hnd.dsa.ds;

import xyz.hnd.dsa.model.Patient;
import java.util.ArrayList;
import java.util.List;

public class PatientListImpl implements PatientListADT {

    private List<Patient> storage;

    public PatientListImpl() {
        this.storage = new ArrayList<>();
    }

    @Override
    public void addPatient(Patient patient) {
        if (patient != null) {
            storage.add(patient); // oldest -> newest
        }
    }

    @Override
    public Patient getNewest() {
        if (storage.isEmpty()) {
            return null;
        }
        return storage.get(storage.size() - 1);
    }

    @Override
    public Patient removeNewest() {
        if (storage.isEmpty()) {
            return null;
        }
        return storage.remove(storage.size() - 1);
    }

    @Override
    public int size() {
        return storage.size();
    }

    @Override
    public Iterable<Patient> newestToOldest() {
        List<Patient> result = new ArrayList<>();
        for (int i = storage.size() - 1; i >= 0; i--) {
            result.add(storage.get(i));
        }
        return result;
    }
}
