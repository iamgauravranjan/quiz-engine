package com.gg.quiz.strategy;

import com.gg.quiz.model.AttemptAnswer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NegativeMarkingScoring implements ScoringStrategy {

    @Value("${quiz.negativeMark}")
    private double negativeMark;

    @Override
    public double calculate(List<AttemptAnswer> answers, int timeTakenSec) {
        long correct = answers.stream().filter(AttemptAnswer::isCorrect).count();
        long wrong = answers.size() - correct;
        return correct - (wrong * negativeMark);
    }
}
