package com.mhcpms.model;

public enum Role {
    PATIENT("Patient"),
    DOCTOR("Doctor"),
    RECEPTIONIST("Receptionist"),
    ADMIN("Administrator");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
