package com.mhcpms.model;

public class Department {
    private String departmentId;
    private String name;
    private String description;
    private String headDoctor;

    public Department(String departmentId, String name, String description, String headDoctor) {
        setDepartmentId(departmentId);
        setName(name);
        setDescription(description);
        setHeadDoctor(headDoctor);
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        if (departmentId == null || departmentId.isBlank()) {
            throw new IllegalArgumentException("Department ID cannot be empty.");
        }
        this.departmentId = departmentId.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Department name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public String getHeadDoctor() {
        return headDoctor;
    }

    public void setHeadDoctor(String headDoctor) {
        this.headDoctor = (headDoctor == null) ? "Unassigned" : headDoctor.trim();
    }

    @Override
    public String toString() {
        return name;
    }
}
