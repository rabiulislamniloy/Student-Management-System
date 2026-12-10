package com.university.cgpa.model;

import com.university.cgpa.exception.InvalidAcademicDataException;

/**
 * Core Course: standard 3.0 credits (or custom credit e.g. 1.0 for FYDP Title Defense)
 * at 5,200 BDT per credit.
 */
public class CoreCourse extends Course {
    public static final double DEFAULT_CREDIT_HOURS = 3.0;
    public static final double RATE_PER_CREDIT = 5200.0;
    private final double creditHours;

    public CoreCourse(String courseCode, String courseTitle, Double gradePoint)
            throws InvalidAcademicDataException {
        this(courseCode, courseTitle, gradePoint, DEFAULT_CREDIT_HOURS);
    }

    public CoreCourse(String courseCode, String courseTitle, Double gradePoint, double creditHours)
            throws InvalidAcademicDataException {
        super(courseCode, courseTitle, gradePoint);
        if (creditHours <= 0.0) {
            throw new InvalidAcademicDataException("credit", "Course credit must be positive.");
        }
        this.creditHours = creditHours;
    }

    @Override
    public String getCourseType() {
        return "CORE";
    }

    @Override
    public double getCredit() {
        return creditHours;
    }

    @Override
    public double getTuitionPerCredit() {
        return RATE_PER_CREDIT;
    }
}
