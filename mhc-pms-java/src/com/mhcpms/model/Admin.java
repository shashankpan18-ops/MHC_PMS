package com.mhcpms.model;

import java.util.List;

public class Admin extends User {
    private String adminLevel;

    public Admin(String userId, String name, String email, String password, String phone, String adminLevel) {
        super(userId, name, email, password, Role.ADMIN, phone);
        setAdminLevel(adminLevel);
    }

    @Override
    public String getDashboardTitle() {
        return "Apollo MindCare — Hospital Administration & Analytics";
    }

    @Override
    public List<String> getPermissions() {
        return List.of("MANAGE_STAFF", "VIEW_ANALYTICS", "AUDIT_DIRECTORY",
                "MANAGE_DEPARTMENTS", "FULL_SYSTEM_ACCESS");
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(String adminLevel) {
        this.adminLevel = (adminLevel == null || adminLevel.isBlank()) ? "Chief Operations Admin" : adminLevel.trim();
    }
}
