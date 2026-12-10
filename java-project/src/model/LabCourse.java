package com.university.cgpa.model;

import com.university.cgpa.exception.InvalidAcademicDataException;

/**
 * Lab Course: 1.5 credits at 5,800 BDT per credit.
 */
public class LabCourse extends Course {
    public static final double CREDIT_HOURS = 1.5;
    public static final double RATE_PER_CREDIT = 5800.0;

    public LabCourse(String courseCode, String courseTitle, Double gradePoint)
            throws InvalidAcademicDataException {
        super(courseCode, courseTitle, gradePoint);
    }

    @Override
    public String getCourseType() {
        return "LAB";
    }

    @Override
    public double getCredit() {
        return CREDIT_HOURS;
    }

    @Override
    public double getTuitionPerCredit() {
        return RATE_PER_CREDIT;
    }
}
