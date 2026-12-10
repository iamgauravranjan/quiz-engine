package com.gg.quiz.strategy;

import com.gg.quiz.model.Question;

import java.util.List;

public interface QuestionSelector {
    List<Question> select(String subject, int count, int studentId);
}
