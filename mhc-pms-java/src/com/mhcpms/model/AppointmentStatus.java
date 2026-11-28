package com.mhcpms.model;

public enum AppointmentStatus {
    SCHEDULED("Scheduled"),
    CHECKED_IN("Checked-In"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    AppointmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
