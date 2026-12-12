package com.university.cgpa.exception;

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
