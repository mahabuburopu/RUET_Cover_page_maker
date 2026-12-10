package com.ruet.covergen.model;

/**
 * Encapsulates student identity details shown under "Submitted by".
 */
public final class StudentInfo {
    private final String name;
    private final String roll;
    private final String section;
    private final String session;
    private final String department;

    public StudentInfo(String name, String roll, String section, String session, String department) {
        this.name = safeTrim(name);
        this.roll = safeTrim(roll);
        this.section = safeTrim(section);
        this.session = safeTrim(session);
        this.department = safeTrim(department);
    }

    public StudentInfo(String name, String roll, String session, String department) {
        this(name, roll, "", session, department);
    }

    public StudentInfo(String name, String roll, String department) {
        this(name, roll, "", "", department);
    }

    public String getName() {
        return name;
    }

    public String getRoll() {
        return roll;
    }

    public String getSection() {
        return section;
    }

    public String getSession() {
        return session;
    }

    public String getDepartment() {
        return department;
    }

    public String getFormattedDepartment() {
        if (department.isEmpty()) {
            return "";
        }
        if (department.toLowerCase().startsWith("department of")) {
            return department;
        }
        return "Department of " + department;
    }

    private static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
