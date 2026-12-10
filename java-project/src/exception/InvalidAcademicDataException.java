package com.university.cgpa.exception;

/**
 * Custom checked exception thrown when student, course, GPA, or semester inputs
 * violate academic rules. Demonstrates Java Exception Handling.
 */
public class InvalidAcademicDataException extends Exception {
    private final String fieldName;

    public InvalidAcademicDataException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
