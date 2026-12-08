package com.gg.quiz.model;

public class AttemptAnswer {
    private int id;
    private int attemptId;
    private int questionId;
    private String givenAnswer;
    private boolean correct;

    public AttemptAnswer(int id, int attemptId, int questionId,
                         String givenAnswer, boolean correct) {
        this.id = id;
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.givenAnswer = givenAnswer;
        this.correct = correct;
    }

    public int getId() { return id; }
    public int getAttemptId() { return attemptId; }
    public int getQuestionId() { return questionId; }
    public String getGivenAnswer() { return givenAnswer; }
    public boolean isCorrect() { return correct; }

    @Override
    public String toString() {
        return "AttemptAnswer{questionId=" + questionId + ", givenAnswer='" + givenAnswer +
                "', correct=" + correct + "}";
    }
}