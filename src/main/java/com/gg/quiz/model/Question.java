package com.gg.quiz.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Question {
    private int id;
    private String subject;
    private String difficulty;
    private String type;
    private String questionText;
    private String options;
    private String correctAnswer;

    public Question(int id, String subject, String difficulty, String type, String questionText, String option, String correctAnswer) {
        this.id = id;
        this.subject = subject;
        this.difficulty = difficulty;
        this.type = type;
        this.questionText = questionText;
        this.options = option;
        this.correctAnswer = correctAnswer;
    }

    public int getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getType() {
        return type;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getOption() {
        return options;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }



    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", subject='" + subject + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", type='" + type + '\'' +
                ", questionText='" + questionText + '\'' +
                ", option='" + options + '\'' +
                ", correctAnswer='" + correctAnswer + '\'' +
                '}';
    }

    public List<String> getOptionList() {
        if (options == null || options.isBlank()) {
            return new ArrayList<>();
        }
        return Arrays.asList(options.split(","));
    }


}
