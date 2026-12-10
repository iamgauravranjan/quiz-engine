package com.gg.quiz.exception;

public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String email) {
        super("No student registered with email " + email);
    }
}
