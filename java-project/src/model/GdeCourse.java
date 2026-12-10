package com.university.cgpa.model;

import com.university.cgpa.exception.InvalidAcademicDataException;

/**
 * GDE (General Education) Course: 3.0 credits at 3,400 BDT per credit.
 */
public class GdeCourse extends Course {
    public static final double CREDIT_HOURS = 3.0;
    public static final double RATE_PER_CREDIT = 3400.0;

    public GdeCourse(String courseCode, String courseTitle, Double gradePoint)
            throws InvalidAcademicDataException {
        super(courseCode, courseTitle, gradePoint);
    }

    @Override
    public String getCourseType() {
        return "GDE";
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
