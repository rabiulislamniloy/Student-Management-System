package com.university.cgpa.model;

import com.university.cgpa.exception.InvalidAcademicDataException;
import com.university.cgpa.scholarship.AdmissionWaiverPolicy;
import com.university.cgpa.scholarship.AdmissionWaiverTier;
import com.university.cgpa.scholarship.ScholarshipPolicy;
import com.university.cgpa.scholarship.SemesterResultScholarshipPolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Student entity encapsulating academic records up to 12 semesters,
 * cumulative CGPA calculation, polymorphic scholarship evaluation, and 12-semester fee ledger.
 */
public class Student {
    public static final int MAX_SEMESTERS = 12;

    private final String studentId;
    private String studentName;
    private AdmissionWaiverTier admissionWaiverTier;
    private final ArrayList<Semester> semesters;

    private final ScholarshipPolicy admissionPolicy;
    private final ScholarshipPolicy semesterResultPolicy;

    public Student(String studentId, String studentName, AdmissionWaiverTier tier)
            throws InvalidAcademicDataException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new InvalidAcademicDataException("studentId", "Student ID is required.");
        }
        setStudentName(studentName);
        this.studentId = studentId.trim();
        this.admissionWaiverTier = tier == null ? AdmissionWaiverTier.BELOW_475 : tier;
        this.semesters = new ArrayList<>();
        this.admissionPolicy = new AdmissionWaiverPolicy(this.admissionWaiverTier);
        this.semesterResultPolicy = new SemesterResultScholarshipPolicy();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public final void setStudentName(String studentName) throws InvalidAcademicDataException {
        if (studentName == null || studentName.trim().isEmpty()) {
            throw new InvalidAcademicDataException("studentName", "Student name is required.");
        }
        this.studentName = studentName.trim();
    }

    public AdmissionWaiverTier getAdmissionWaiverTier() {
        return admissionWaiverTier;
    }

    public List<Semester> getSemesters() {
        return Collections.unmodifiableList(semesters);
    }

    public Semester getOrCreateSemester(int semesterNumber, String termLabel)
            throws InvalidAcademicDataException {
        if (semesterNumber < 1 || semesterNumber > MAX_SEMESTERS) {
            throw new InvalidAcademicDataException(
                "semesterNumber",
                "Only semesters 1 through 12 are supported."
            );
        }
        for (Semester s : semesters) {
            if (s.getSemesterNumber() == semesterNumber) {
                return s;
            }
        }
        Semester created = new Semester(semesterNumber, termLabel);
        semesters.add(created);
        semesters.sort((a, b) -> Integer.compare(a.getSemesterNumber(), b.getSemesterNumber()));
        return created;
    }

    public double getPreviousSemesterSgpa(int semesterNumber) {
        if (semesterNumber <= 1) {
            return 0.0;
        }
        for (Semester s : semesters) {
            if (s.getSemesterNumber() == semesterNumber - 1) {
                return s.getCalculatedSgpa();
            }
        }
        return 0.0;
    }

    public double getEffectiveWaiverForSemester(int semesterNumber) {
        double prevSgpa = getPreviousSemesterSgpa(semesterNumber);
        double admissionWaiver = admissionPolicy.evaluateWaiverPercentage(semesterNumber, prevSgpa);
        double meritWaiver = semesterResultPolicy.evaluateWaiverPercentage(semesterNumber, prevSgpa);
        return Math.max(admissionWaiver, meritWaiver);
    }

    public String getAdmissionWaiverStatus(int semesterNumber) {
        double prevSgpa = getPreviousSemesterSgpa(semesterNumber);
        return admissionPolicy.describeStatus(semesterNumber, prevSgpa);
    }

    public String getMeritScholarshipStatus(int semesterNumber) {
        double prevSgpa = getPreviousSemesterSgpa(semesterNumber);
        return semesterResultPolicy.describeStatus(semesterNumber, prevSgpa);
    }

    public double calculateCumulativeCgpa() {
        double totalCredits = 0.0;
        double totalQualityPoints = 0.0;
        for (Semester sem : semesters) {
            if (!sem.isGraded()) {
                continue;
            }
            double semCredits = sem.getGradedCredits() > 0.0 ? sem.getGradedCredits() : sem.getTotalCredits();
            if (semCredits > 0.0) {
                totalCredits += semCredits;
                totalQualityPoints += semCredits * sem.getCalculatedSgpa();
            }
        }
        if (totalCredits <= 0.0) {
            return 0.0;
        }
        return Math.round((totalQualityPoints / totalCredits) * 100.0) / 100.0;
    }

    public double calculateTotalCreditsCompleted() {
        double sum = 0.0;
        for (Semester sem : semesters) {
            if (sem.isGraded()) {
                sum += sem.getTotalCredits();
            }
        }
        return sum;
    }

    public double calculateTotalPayableAllSemesters() {
        double grandTotal = 0.0;
        for (Semester sem : semesters) {
            if (sem.isGraded()) {
                double waiver = getEffectiveWaiverForSemester(sem.getSemesterNumber());
                grandTotal += sem.calculateTotalPayable(waiver);
            }
        }
        return grandTotal;
    }

    public double calculateTotalNetTuitionAllSemesters() {
        double totalTuition = 0.0;
        for (Semester sem : semesters) {
            if (sem.isGraded()) {
                double waiver = getEffectiveWaiverForSemester(sem.getSemesterNumber());
                totalTuition += sem.calculateNetTuitionFee(waiver);
            }
        }
        return totalTuition;
    }
}
