package com.mhcpms.model;

import java.util.List;

public class Patient extends User {
    private String dateOfBirth;
    private String bloodGroup;
    private String emergencyContact;
    private String wellnessGoal;

    public Patient(String userId, String name, String email, String password, String phone,
                   String dateOfBirth, String bloodGroup, String emergencyContact) {
        super(userId, name, email, password, Role.PATIENT, phone);
        setDateOfBirth(dateOfBirth);
        setBloodGroup(bloodGroup);
        setEmergencyContact(emergencyContact);
        this.wellnessGoal = "Maintain balanced sleep, mindfulness, and regular therapy follow-ups.";
    }

    @Override
    public String getDashboardTitle() {
        return "Apollo MindCare — Patient Wellness Portal";
    }

    @Override
    public List<String> getPermissions() {
        return List.of("BOOK_APPOINTMENT", "VIEW_OWN_APPOINTMENTS", "CANCEL_OWN_APPOINTMENT",
                "VIEW_OWN_EHR", "UPDATE_OWN_PROFILE");
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = (dateOfBirth == null || dateOfBirth.isBlank()) ? "1995-01-01" : dateOfBirth.trim();
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = (bloodGroup == null || bloodGroup.isBlank()) ? "O+" : bloodGroup.trim().toUpperCase();
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = (emergencyContact == null || emergencyContact.isBlank()) ? "Not Specified" : emergencyContact.trim();
    }

    public String getWellnessGoal() {
        return wellnessGoal;
    }

    public void setWellnessGoal(String wellnessGoal) {
        this.wellnessGoal = (wellnessGoal == null) ? "" : wellnessGoal.trim();
    }
}
