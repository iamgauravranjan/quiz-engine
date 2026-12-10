package com.gg.quiz.strategy;

import com.gg.quiz.model.AttemptAnswer;

import java.util.List;

public interface ScoringStrategy {
    double calculate(List<AttemptAnswer> answers, int timeTakenSec);
}
