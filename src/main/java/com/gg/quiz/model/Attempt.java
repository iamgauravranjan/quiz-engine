package com.gg.quiz.model;

import java.time.LocalDateTime;

public class Attempt {
    private int id;
    private int studentId;
    private String subject;
    private double score;
    private int timeTakenSec;
    private LocalDateTime dateTime;

    public Attempt(int id, int studentId, String subject, double score, int timeTakenSec, LocalDateTime dateTime) {
        this.id = id;
        this.studentId = studentId;
        this.subject = subject;
        this.score = score;
        this.timeTakenSec = timeTakenSec;
        this.dateTime = dateTime;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public int getTimeTakenSec() {
        return timeTakenSec;
    }

    public void setTimeTakenSec(int timeTakenSec) {
        this.timeTakenSec = timeTakenSec;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    @Override
    public String toString() {
        return "Attempt{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", subject='" + subject + '\'' +
                ", score=" + score +
                ", timeTakenSec=" + timeTakenSec +
                ", dateTime=" + dateTime +
                '}';
    }
}
