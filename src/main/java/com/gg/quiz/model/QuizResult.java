package com.gg.quiz.model;

import java.util.Map;

public class QuizResult {
    private double score;
    private int correct;
    private int wrong;
    private Map<String, Integer> correctPerSubject;

    public QuizResult(double score, int correct, int wrong, Map<String, Integer> correctPerSubject) {
        this.score = score;
        this.correct = correct;
        this.wrong = wrong;
        this.correctPerSubject = correctPerSubject;
    }

    public double getScore() { return score; }
    public int getCorrect() { return correct; }
    public int getWrong() { return wrong; }
    public Map<String, Integer> getCorrectPerSubject() { return correctPerSubject; }

    @Override
    public String toString() {
        return "QuizResult{score=" + score + ", correct=" + correct + ", wrong=" + wrong + "}";
    }
}
