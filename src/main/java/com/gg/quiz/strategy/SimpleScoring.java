package com.gg.quiz.strategy;

import com.gg.quiz.model.AttemptAnswer;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Primary
public class SimpleScoring implements ScoringStrategy {

    @Override
    public double calculate(List<AttemptAnswer> answers, int timeTakenSec) {
        return answers.stream().filter(AttemptAnswer::isCorrect).count();
    }
}
