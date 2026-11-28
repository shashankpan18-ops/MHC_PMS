package com.mhcpms.model;

import java.util.Objects;

public class MedicalRecord {
    private String recordId;
    private String patientId;
    private String doctorId;
    private String doctorName;
    private String date;
    private String diagnosis;
    private String clinicalNotes;
    private int assessmentScore; // e.g., PHQ-9 / GAD-7 score (0 - 27)
    private RiskLevel riskLevel;
    private String prescription;

    public MedicalRecord(String recordId, String patientId, String doctorId, String doctorName,
                         String date, String diagnosis, String clinicalNotes,
                         int assessmentScore, RiskLevel riskLevel, String prescription) {
        setRecordId(recordId);
        setPatientId(patientId);
        setDoctorId(doctorId);
        setDoctorName(doctorName);
        setDate(date);
        setDiagnosis(diagnosis);
        setClinicalNotes(clinicalNotes);
        setAssessmentScore(assessmentScore);
        setRiskLevel(riskLevel);
        setPrescription(prescription);
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        if (recordId == null || recordId.isBlank()) {
            throw new IllegalArgumentException("Record ID cannot be empty.");
        }
        this.recordId = recordId.trim();
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = Objects.requireNonNull(patientId, "Patient ID is required.").trim();
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = Objects.requireNonNull(doctorId, "Doctor ID is required.").trim();
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = Objects.requireNonNull(doctorName, "Doctor name is required.").trim();
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = Objects.requireNonNull(date, "Date is required.").trim();
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        if (diagnosis == null || diagnosis.isBlank()) {
            throw new IllegalArgumentException("Diagnosis cannot be empty.");
        }
        this.diagnosis = diagnosis.trim();
    }

    public String getClinicalNotes() {
        return clinicalNotes;
    }

    public void setClinicalNotes(String clinicalNotes) {
        if (clinicalNotes == null || clinicalNotes.isBlank()) {
            throw new IllegalArgumentException("Clinical notes cannot be empty.");
        }
        this.clinicalNotes = clinicalNotes.trim();
    }

    public int getAssessmentScore() {
        return assessmentScore;
    }

    public void setAssessmentScore(int assessmentScore) {
        if (assessmentScore < 0 || assessmentScore > 27) {
            throw new IllegalArgumentException("Assessment score must be between 0 and 27.");
        }
        this.assessmentScore = assessmentScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = Objects.requireNonNull(riskLevel, "Risk level cannot be null.");
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = (prescription == null || prescription.isBlank())
                ? "Non-pharmacological CBT / Supportive Therapy"
                : prescription.trim();
    }
}
