package com.mhcpms.model;

public class Receipt {
    private String receiptId;
    private String appointmentId;
    private String patientId;
    private String patientName;
    private String doctorName;
    private double amount;
    private String issuedAt;
    private String issuedBy;

    public Receipt(String receiptId, String appointmentId, String patientId, String patientName,
                   String doctorName, double amount, String issuedAt, String issuedBy) {
        this.receiptId = receiptId;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.amount = amount;
        this.issuedAt = issuedAt;
        this.issuedBy = issuedBy;
    }

    public String getReceiptId() {
        return receiptId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public double getAmount() {
        return amount;
    }

    public String getIssuedAt() {
        return issuedAt;
    }

    public String getIssuedBy() {
        return issuedBy;
    }
}
