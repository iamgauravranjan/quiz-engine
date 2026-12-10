package com.gg.quiz.strategy;

import com.gg.quiz.model.AttemptAnswer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TimeBonusScoring implements ScoringStrategy {

    @Value("${quiz.timeLimitSec}")
    private int timeLimitSec;

    @Override
    public double calculate(List<AttemptAnswer> answers, int timeTakenSec) {
        double score = answers.stream().filter(AttemptAnswer::isCorrect).count();
        if (score > 0 && timeTakenSec < timeLimitSec / 2) {
            score += 0.5;
        }
        return score;
    }
}
