package com.mhcpms.model;

import java.util.List;

public class Receptionist extends User {
    private String deskNumber;
    private String shift;

    public Receptionist(String userId, String name, String email, String password, String phone,
                        String deskNumber, String shift) {
        super(userId, name, email, password, Role.RECEPTIONIST, phone);
        setDeskNumber(deskNumber);
        setShift(shift);
    }

    @Override
    public String getDashboardTitle() {
        return "Apollo MindCare — Front Desk & Appointment Operations";
    }

    @Override
    public List<String> getPermissions() {
        return List.of("REGISTER_PATIENT", "SCHEDULE_APPOINTMENT", "RESCHEDULE_APPOINTMENT",
                "CHECK_IN_PATIENT", "GENERATE_RECEIPT");
    }

    public String getDeskNumber() {
        return deskNumber;
    }

    public void setDeskNumber(String deskNumber) {
        this.deskNumber = (deskNumber == null || deskNumber.isBlank()) ? "Desk-01" : deskNumber.trim();
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = (shift == null || shift.isBlank()) ? "Morning (08:00 - 16:00)" : shift.trim();
    }
}
