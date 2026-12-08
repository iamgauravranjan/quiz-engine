package com.gg.quiz.model;

import java.util.ArrayList;
import java.util.Map;

public class QuizResult {
     private double score;
     private int correct;
     private int wrong;
     private Map<String,Integer> correctPerSubject;

    public QuizResult(double score, int correct, int wrong, Map<String, Integer> correctPerSubject) {
        this.score = score;
        this.correct = correct;
        this.wrong = wrong;
        this.correctPerSubject = correctPerSubject;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public int getCorrect() {
        return correct;
    }

    public void setCorrect(int correct) {
        this.correct = correct;
    }

    public int getWrong() {
        return wrong;
    }

    public void setWrong(int wrong) {
        this.wrong = wrong;
    }

    public Map<String, Integer> getCorrectPerSubject() {
        return correctPerSubject;
    }

    public void setCorrectPerSubject(Map<String, Integer> correctPerSubject) {
        this.correctPerSubject = correctPerSubject;
    }

    @Override
    public String toString() {
        return "QuizResult{" +
                "score=" + score +
                ", correct=" + correct +
                ", wrong=" + wrong +
                ", correctPerSubject=" + correctPerSubject +
                '}';
    }
}
