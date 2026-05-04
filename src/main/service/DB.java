package service;

import java.time.LocalDateTime;
import java.time.LocalTime;

import ds.LinkedListImpl;
import ds.LinkedStack;
import model.Doctor;
import model.MedicalHistory;
import model.Patient;
import model.Schedule;

public class DB {

    private final LinkedStack<Patient> patients; // top item is the newest patient
    private final LinkedListImpl<Doctor> doctors = new LinkedListImpl<>();
    private final LinkedListImpl<Schedule> schedules = new LinkedListImpl<>();

    public DB() {
        // initial stack capacity
        this.patients = new LinkedStack<>(100);
        loadSampleData();
    }

    private void loadSampleData() {
        // sample patients

        LinkedListImpl<MedicalHistory> mhAhmed = new LinkedListImpl<>();
        mhAhmed.add(new MedicalHistory("Type 2 Diabetes", "2023-05-10", "Metformin 500mg twice daily"));
        mhAhmed.add(new MedicalHistory("High Cholesterol", "2024-01-20", "Atorvastatin 20mg"));

        LinkedListImpl<MedicalHistory> mhNisha = new LinkedListImpl<>();
        mhNisha.add(new MedicalHistory("Migraine", "2022-11-15", "Sumatriptan as needed"));
        mhNisha.add(new MedicalHistory("Thyroid (Hypothyroidism)", "2024-08-05", "Levothyroxine 75mcg"));

        LinkedListImpl<MedicalHistory> mhRavi = new LinkedListImpl<>();
        mhRavi.add(new MedicalHistory("Asthma", "2019-03-22", "Salbutamol inhaler"));
        mhRavi.add(new MedicalHistory("Allergic Rhinitis", "2023-07-12", "Fluticasone nasal spray"));

        LinkedListImpl<MedicalHistory> mhPriya = new LinkedListImpl<>();
        mhPriya.add(new MedicalHistory("Pregnancy (32 weeks)", "2025-06-01", "Prenatal vitamins, folic acid"));

        // push older records first so latest is on top
        patients.push(new Patient("P101", "Ahmed Hassan", 52, "0778456123",
                "ahmed@example.com", "Dehiwala", "pass123", mhAhmed));
        patients.push(new Patient("P102", "Nisha Fernando", 38, "0712345678",
                "nisha@example.com", "Colombo 07", "pass123", mhNisha));
        patients.push(new Patient("P103", "Ravi Perera", 29, "0765567890",
                "ravi@example.com", "Kandy", "pass123", mhRavi));
        patients.push(new Patient("P104", "Priya Wijesinghe", 31, "0789123456",
                "priya@example.com", "Nugegoda", "pass123", mhPriya));

        // sample doctors

        LinkedListImpl<LocalTime> cardiSlots = new LinkedListImpl<>();
        cardiSlots.add(LocalTime.of(8, 0));
        cardiSlots.add(LocalTime.of(15, 0));

        LinkedListImpl<LocalTime> gynaeSlots = new LinkedListImpl<>();
        gynaeSlots.add(LocalTime.of(9, 30));
        gynaeSlots.add(LocalTime.of(16, 30));

        LinkedListImpl<LocalTime> dermSlots = new LinkedListImpl<>();
        dermSlots.add(LocalTime.of(10, 0));
        dermSlots.add(LocalTime.of(17, 0));

        LinkedListImpl<LocalTime> neuroSlots = new LinkedListImpl<>();
        neuroSlots.add(LocalTime.of(7, 30));

        doctors.add(new Doctor("D101", "Dr. Lakshmi Silva", "Cardiologist",
                cardiSlots, 3500.00, "0771234567", "lakshmi.silva@hospital.lk",
                "lakshmi", "cardio2025"));

        doctors.add(new Doctor("D102", "Dr. Amara Gunawardena", "Gynaecologist",
                gynaeSlots, 4000.00, "0719876543", "amara.guna@clinic.lk",
                "amara", "gynae123"));

        doctors.add(new Doctor("D103", "Dr. Kamal Rajapaksa", "Dermatologist",
                dermSlots, 3200.00, "0765554321", "kamal.raj@skincenter.lk",
                "kamal", "skinpro"));

        doctors.add(new Doctor("D104", "Dr. Sunil Mendis", "Neurologist",
                neuroSlots, 4500.00, "0781112233", "sunil.mendis@neuro.lk",
                "sunil", "neuro2025"));

        // sample schedules (December 2025)

        Schedule cardioMon = new Schedule("S101",
                LocalDateTime.of(2025, 12, 22, 8, 0),
                doctors.get(0), 3);
        cardioMon.generateSlots();
        schedules.add(cardioMon);

        Schedule gynaeTue = new Schedule("S102",
                LocalDateTime.of(2025, 12, 23, 9, 30),
                doctors.get(1), 6);
        gynaeTue.generateSlots();
        schedules.add(gynaeTue);

        Schedule dermWed = new Schedule("S103",
                LocalDateTime.of(2025, 12, 24, 10, 0),
                doctors.get(2), 7);
        dermWed.generateSlots();
        schedules.add(dermWed);

        Schedule neuroThu = new Schedule("S104",
                LocalDateTime.of(2025, 12, 25, 7, 30),
                doctors.get(3), 5);
        neuroThu.generateSlots();
        schedules.add(neuroThu);

        Schedule cardioFriEve = new Schedule("S105",
                LocalDateTime.of(2025, 12, 26, 15, 0),
                doctors.get(0), 6);
        cardioFriEve.generateSlots();
        schedules.add(cardioFriEve);
    }

    // add patient to stack
    public void addPatient(Patient patient) {
        patients.push(patient);
    }

    // return patient stack
    public LinkedStack<Patient> getPatientStack() {
        return patients;
    }

    // find patient by id without changing final stack order
    public Patient findPatientById(String id) {
        LinkedStack<Patient> tempStack = new LinkedStack<>(patients.size());
        Patient found = null;

        while (!patients.isEmpty()) {
            Patient current = patients.pop();
            if (current.getId().equalsIgnoreCase(id)) {
                found = current;
            }
            tempStack.push(current);
        }

        // Restore original stack
        while (!tempStack.isEmpty()) {
            patients.push(tempStack.pop());
        }

        return found;
    }

    public LinkedListImpl<Doctor> getDoctors() { return doctors; }

    public LinkedListImpl<Schedule> getSchedules() { return schedules; }

    public Doctor findDoctorById(String id) {
        for (Doctor d : doctors) {
            if (d.getId().equalsIgnoreCase(id)) return d;
        }
        return null;
    }

    public Schedule findScheduleById(String id) {
        for (Schedule s : schedules) {
            if (s.getId().equalsIgnoreCase(id)) return s;
        }
        return null;
    }
}