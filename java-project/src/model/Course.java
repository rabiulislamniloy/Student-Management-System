package com.university.cgpa.model;

import com.university.cgpa.exception.InvalidAcademicDataException;

/**
 * Abstract base class representing a university course.
 * Supports nullable gradePoint so curriculum courses can be added without pre-filled grades.
 */
public abstract class Course {
    private final String courseCode;
    private final String courseTitle;
    private Double gradePoint; // null when ungraded, or 0.00 to 4.00

    protected Course(String courseCode, String courseTitle, Double gradePoint)
            throws InvalidAcademicDataException {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new InvalidAcademicDataException("courseCode", "Course code cannot be empty.");
        }
        if (courseTitle == null || courseTitle.trim().isEmpty()) {
            throw new InvalidAcademicDataException("courseTitle", "Course title cannot be empty.");
        }
        setGradePoint(gradePoint);
        this.courseCode = courseCode.trim().toUpperCase();
        this.courseTitle = courseTitle.trim();
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public Double getGradePoint() {
        return gradePoint;
    }

    public boolean isGraded() {
        return gradePoint != null;
    }

    public final void setGradePoint(Double gradePoint) throws InvalidAcademicDataException {
        if (gradePoint != null && (gradePoint < 0.0 || gradePoint > 4.0)) {
            throw new InvalidAcademicDataException(
                "gradePoint",
                "Grade point must be between 0.00 and 4.00."
            );
        }
        this.gradePoint = gradePoint == null ? null : Math.round(gradePoint * 100.0) / 100.0;
    }

    public abstract String getCourseType();
    public abstract double getCredit();
    public abstract double getTuitionPerCredit();

    public double calculateGrossTuition() {
        return getCredit() * getTuitionPerCredit();
    }

    public double calculateQualityPoints() {
        return gradePoint == null ? 0.0 : getCredit() * gradePoint;
    }
}
