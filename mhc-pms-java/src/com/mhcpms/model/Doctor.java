package com.mhcpms.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Doctor extends User {
    private String department;
    private String specialization;
    private double consultationFee;
    private boolean available;
    private final List<String> availableSlots;

    public Doctor(String userId, String name, String email, String password, String phone,
                  String department, String specialization, double consultationFee, boolean available) {
        super(userId, name, email, password, Role.DOCTOR, phone);
        setDepartment(department);
        setSpecialization(specialization);
        setConsultationFee(consultationFee);
        this.available = available;
        this.availableSlots = new ArrayList<>(List.of(
                "09:30 AM", "10:30 AM", "11:30 AM", "02:00 PM", "03:30 PM", "05:00 PM"
        ));
    }

    @Override
    public String getDashboardTitle() {
        return "Apollo MindCare — Clinician & EHR Workspace";
    }

    @Override
    public List<String> getPermissions() {
        return List.of("VIEW_ASSIGNED_SCHEDULE", "VIEW_PATIENT_EHR", "CREATE_MEDICAL_RECORD",
                "ASSIGN_RISK_LEVEL", "ISSUE_PRESCRIPTION", "TOGGLE_AVAILABILITY");
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }
        this.department = department.trim();
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = (specialization == null || specialization.isBlank()) ? "General Mental Health" : specialization.trim();
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative.");
        }
        this.consultationFee = consultationFee;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public List<String> getAvailableSlots() {
        return Collections.unmodifiableList(availableSlots);
    }

    public void setAvailableSlots(List<String> slots) {
        this.availableSlots.clear();
        if (slots != null) {
            this.availableSlots.addAll(slots);
        }
    }
}
