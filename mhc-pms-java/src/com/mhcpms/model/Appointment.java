package com.mhcpms.model;

import java.util.Objects;

public class Appointment {
    private String appointmentId;
    private String patientId;
    private String patientName;
    private String doctorId;
    private String doctorName;
    private String department;
    private String date;
    private String timeSlot;
    private AppointmentStatus status;
    private String reason;
    private double fee;

    public Appointment(String appointmentId, String patientId, String patientName,
                       String doctorId, String doctorName, String department,
                       String date, String timeSlot, AppointmentStatus status,
                       String reason, double fee) {
        setAppointmentId(appointmentId);
        setPatientId(patientId);
        setPatientName(patientName);
        setDoctorId(doctorId);
        setDoctorName(doctorName);
        setDepartment(department);
        setDate(date);
        setTimeSlot(timeSlot);
        setStatus(status);
        setReason(reason);
        setFee(fee);
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new IllegalArgumentException("Appointment ID cannot be empty.");
        }
        this.appointmentId = appointmentId.trim();
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = Objects.requireNonNull(patientId, "Patient ID is required.").trim();
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = Objects.requireNonNull(patientName, "Patient name is required.").trim();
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

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = Objects.requireNonNull(department, "Department is required.").trim();
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        if (date == null || date.isBlank()) {
            throw new IllegalArgumentException("Appointment date cannot be empty.");
        }
        this.date = date.trim();
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        if (timeSlot == null || timeSlot.isBlank()) {
            throw new IllegalArgumentException("Time slot cannot be empty.");
        }
        this.timeSlot = timeSlot.trim();
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = Objects.requireNonNull(status, "Status cannot be null.");
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = (reason == null || reason.isBlank()) ? "General Mental Health Consultation" : reason.trim();
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        if (fee < 0) {
            throw new IllegalArgumentException("Fee cannot be negative.");
        }
        this.fee = fee;
    }
}
