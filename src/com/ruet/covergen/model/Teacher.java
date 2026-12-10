package com.ruet.covergen.model;

import java.util.Objects;

/**
 * Immutable domain model representing a RUET faculty member.
 */
public final class Teacher {
    private final String name;
    private final String designation;
    private final String department;

    public Teacher(String name, String designation, String department) {
        this.name = Objects.requireNonNull(name, "Teacher name must not be null").trim();
        this.designation = Objects.requireNonNull(designation, "Designation must not be null").trim();
        this.department = Objects.requireNonNull(department, "Department must not be null").trim();
    }

    public String getName() {
        return name;
    }

    public String getDesignation() {
        return designation;
    }

    public String getDepartment() {
        return department;
    }

    /**
     * Returns a short department abbreviation for compact dropdown display.
     */
    public String getDepartmentShort() {
        switch (department) {
            case "Computer Science & Engineering":
                return "CSE";
            case "Electrical & Electronic Engineering":
                return "EEE";
            case "Electrical & Computer Engineering":
                return "ECE";
            case "Electronics & Telecommunication Engineering":
                return "ETE";
            case "Civil Engineering":
                return "CE";
            case "Architecture":
                return "Arch";
            case "Urban & Regional Planning":
                return "URP";
            case "Building Engineering & Construction Management":
                return "BECM";
            case "Mechanical Engineering":
                return "ME";
            case "Industrial & Production Engineering":
                return "IPE";
            case "Ceramic & Metallurgical Engineering":
                return "CME";
            case "Mechatronics Engineering":
                return "MTE";
            case "Materials Science & Engineering":
                return "MSE";
            case "Chemical Engineering":
                return "ChE";
            case "Chemistry":
                return "Chem";
            case "Mathematics":
                return "Math";
            case "Physics":
                return "Phy";
            case "Humanities":
                return "Hum";
            case "Institute of Information and Communication Technology":
                return "IICT";
            case "Institute of Energy and Environmental Studies":
                return "IEES";
            default:
                return department;
        }
    }

    public String getFormattedDepartmentLine() {
        String lower = department.toLowerCase();
        if (lower.startsWith("department of") || lower.startsWith("institute of")) {
            return department + ", RUET";
        }
        return "Department of " + department + ", RUET";
    }

    @Override
    public String toString() {
        return name + " — " + designation + " (" + getDepartmentShort() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Teacher)) return false;
        Teacher teacher = (Teacher) o;
        return name.equalsIgnoreCase(teacher.name)
                && designation.equalsIgnoreCase(teacher.designation)
                && department.equalsIgnoreCase(teacher.department);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(), designation.toLowerCase(), department.toLowerCase());
    }
}
