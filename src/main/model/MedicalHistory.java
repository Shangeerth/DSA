package model;

public class MedicalHistory {

    private final String condition;
    private final String diagnosisDate;
    private final String treatment;

    public MedicalHistory(String condition, String diagnosisDate, String treatment) {
        this.condition = condition;
        this.diagnosisDate = diagnosisDate;
        this.treatment = treatment;
    }

    public String getCondition() { return condition; }

    public String getDiagnosisDate() { return diagnosisDate; }

    public String getTreatment() { return treatment; }

    @Override
    public String toString() {
        return "MedicalHistory{condition='" + condition +
               "', diagnosisDate='" + diagnosisDate +
               "', treatment='" + treatment + "'}";
    }
}
