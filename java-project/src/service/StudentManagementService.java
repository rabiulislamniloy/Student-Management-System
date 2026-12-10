package com.university.cgpa.service;

import com.university.cgpa.exception.InvalidAcademicDataException;
import com.university.cgpa.model.Semester;
import com.university.cgpa.model.Student;
import com.university.cgpa.scholarship.AdmissionWaiverTier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Service layer holding ArrayList<Student> and demonstrating explicit
 * try / catch / finally exception handling blocks.
 */
public class StudentManagementService {
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<String> operationLog = new ArrayList<>();

    public StudentManagementService() {
        // Starts with an empty student list
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public Student findById(String studentId) throws InvalidAcademicDataException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new InvalidAcademicDataException("studentId", "Student ID must not be empty.");
        }
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(studentId.trim())) {
                return s;
            }
        }
        throw new InvalidAcademicDataException("studentId", "Student not found: " + studentId);
    }

    public Student registerStudent(String studentId, String name, AdmissionWaiverTier tier)
            throws InvalidAcademicDataException {
        boolean succeeded = false;
        try {
            for (Student existing : students) {
                if (existing.getStudentId().equalsIgnoreCase(studentId.trim())) {
                    throw new InvalidAcademicDataException(
                        "studentId",
                        "A student with ID " + studentId + " already exists."
                    );
                }
            }
            Student created = new Student(studentId, name, tier);
            CurriculumCatalog.populateEightSemesters(created);
            students.add(created);
            succeeded = true;
            return created;
        } catch (InvalidAcademicDataException ex) {
            operationLog.add("Validation failed for student registration: " + ex.getMessage());
            throw ex;
        } finally {
            operationLog.add("registerStudent finished (success=" + succeeded + ")");
        }
    }

    public void addCourseToStudentSemester(
            String studentId,
            int semesterNumber,
            String termLabel,
            String courseType,
            String courseCode,
            String courseTitle,
            String rawGradePoint) throws InvalidAcademicDataException {
        boolean committed = false;
        try {
            Student student = findById(studentId);
            double gp = Double.parseDouble(rawGradePoint.trim());
            Semester semester = student.getOrCreateSemester(semesterNumber, termLabel);
            semester.addCourse(courseType, courseCode, courseTitle, gp);
            committed = true;
        } catch (NumberFormatException nfe) {
            throw new InvalidAcademicDataException(
                "gradePoint",
                "Grade point must be a valid decimal number between 0.00 and 4.00."
            );
        } catch (InvalidAcademicDataException ex) {
            operationLog.add("Course entry rejected: " + ex.getMessage());
            throw ex;
        } finally {
            operationLog.add("addCourseToStudentSemester completed (committed=" + committed + ")");
        }
    }

}
