package com.ruet.covergen.model;

import java.util.Objects;

/**
 * Immutable domain model representing a RUET academic course.
 */
public final class Course {
    private final String code;
    private final String title;
    private final String semester;
    private final String type;

    public Course(String code, String title, String semester, String type) {
        this.code = Objects.requireNonNull(code, "Course code must not be null").trim();
        this.title = Objects.requireNonNull(title, "Course title must not be null").trim();
        this.semester = semester == null ? "" : semester.trim();
        this.type = type == null ? "" : type.trim();
    }

    /**
     * Returns the catalog key (e.g. "CSE 4000 (II)").
     */
    public String getCode() {
        return code;
    }

    /**
     * Returns the printed course code for the cover page (strips variant suffix like " (II)").
     */
    public String getPrintedCode() {
        int idx = code.indexOf(" (");
        return idx > 0 ? code.substring(0, idx).trim() : code;
    }

    public String getTitle() {
        return title;
    }

    public String getSemester() {
        return semester;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return code + " — " + title;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course course = (Course) o;
        return code.equalsIgnoreCase(course.code) && title.equalsIgnoreCase(course.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code.toLowerCase(), title.toLowerCase());
    }
}
