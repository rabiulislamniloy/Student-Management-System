package com.university.cgpa.model;

import com.university.cgpa.exception.InvalidAcademicDataException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents one academic semester (1..12) holding n courses (Core, Lab, GDE).
 */
public class Semester {
    public static final double REGISTRATION_FEE_BDT = 14667.0;

    private final int semesterNumber;
    private final String termLabel;
    private final ArrayList<Course> courses;
    private Double manualSgpaOverride;

    public Semester(int semesterNumber, String termLabel) throws InvalidAcademicDataException {
        if (semesterNumber < 1 || semesterNumber > 12) {
            throw new InvalidAcademicDataException(
                "semesterNumber",
                "Semester number must be between 1 and 12."
            );
        }
        this.semesterNumber = semesterNumber;
        this.termLabel = (termLabel == null || termLabel.trim().isEmpty())
            ? "Semester " + semesterNumber
            : termLabel.trim();
        this.courses = new ArrayList<>();
        this.manualSgpaOverride = null;
    }

    public int getSemesterNumber() {
        return semesterNumber;
    }

    public String getTermLabel() {
        return termLabel;
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public void addCourse(Course course) throws InvalidAcademicDataException {
        if (course == null) {
            throw new InvalidAcademicDataException("course", "Course cannot be null.");
        }
        courses.add(course);
    }

    public void addCourse(String type, String code, String title, Double gradePoint)
            throws InvalidAcademicDataException {
        addCourse(type, code, title, gradePoint, null);
    }

    public void addCourse(String type, String code, String title, Double gradePoint, Double customCredit)
            throws InvalidAcademicDataException {
        Course created;
        String normalized = type == null ? "" : type.trim().toUpperCase();
        switch (normalized) {
            case "CORE":
                created = customCredit != null
                    ? new CoreCourse(code, title, gradePoint, customCredit)
                    : new CoreCourse(code, title, gradePoint);
                break;
            case "LAB":
                created = new LabCourse(code, title, gradePoint);
                break;
            case "GDE":
                created = new GdeCourse(code, title, gradePoint);
                break;
            default:
                throw new InvalidAcademicDataException(
                    "courseType",
                    "Course type must be CORE, LAB, or GDE."
                );
        }
        courses.add(created);
    }

    public void removeCourseAt(int index) throws InvalidAcademicDataException {
        if (index < 0 || index >= courses.size()) {
            throw new InvalidAcademicDataException("courseIndex", "Invalid course index.");
        }
        courses.remove(index);
    }

    public void setManualSgpaOverride(Double sgpa) throws InvalidAcademicDataException {
        if (sgpa != null && (sgpa < 0.0 || sgpa > 4.0)) {
            throw new InvalidAcademicDataException("sgpa", "SGPA must be between 0.00 and 4.00.");
        }
        this.manualSgpaOverride = sgpa == null ? null : Math.round(sgpa * 100.0) / 100.0;
    }

    public double getTotalCredits() {
        double sum = 0.0;
        for (Course c : courses) {
            sum += c.getCredit();
        }
        return sum;
    }

    public double getGradedCredits() {
        double sum = 0.0;
        for (Course c : courses) {
            if (c.isGraded()) {
                sum += c.getCredit();
            }
        }
        return sum;
    }

    public boolean isGraded() {
        if (manualSgpaOverride != null) {
            return true;
        }
        return getGradedCredits() > 0.0;
    }

    public double getCalculatedSgpa() {
        if (manualSgpaOverride != null) {
            return manualSgpaOverride;
        }
        double gradedCredits = getGradedCredits();
        if (gradedCredits <= 0.0) {
            return 0.0;
        }
        double qualityPoints = 0.0;
        for (Course c : courses) {
            if (c.isGraded()) {
                qualityPoints += c.calculateQualityPoints();
            }
        }
        return Math.round((qualityPoints / gradedCredits) * 100.0) / 100.0;
    }

    public double getGrossTuitionFee() {
        double total = 0.0;
        for (Course c : courses) {
            total += c.calculateGrossTuition();
        }
        return total;
    }

    public double calculateWaiverDiscount(double appliedWaiverPercent) {
        return getGrossTuitionFee() * (appliedWaiverPercent / 100.0);
    }

    public double calculateNetTuitionFee(double appliedWaiverPercent) {
        return getGrossTuitionFee() - calculateWaiverDiscount(appliedWaiverPercent);
    }

    public double calculateTotalPayable(double appliedWaiverPercent) {
        if (courses.isEmpty()) {
            return 0.0;
        }
        return calculateNetTuitionFee(appliedWaiverPercent) + REGISTRATION_FEE_BDT;
    }
}
