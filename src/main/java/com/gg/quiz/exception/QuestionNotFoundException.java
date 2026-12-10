package com.gg.quiz.exception;

public class QuestionNotFoundException extends RuntimeException {
    public QuestionNotFoundException(int id) {
        super("Question not found with id " + id);
    }

    public QuestionNotFoundException(String message) {
        super(message);
    }
}
