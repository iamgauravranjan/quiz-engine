package com.gg.quiz.service;

import com.gg.quiz.dao.AttemptDao;
import com.gg.quiz.exception.QuestionNotFoundException;
import com.gg.quiz.model.Attempt;
import com.gg.quiz.model.AttemptAnswer;
import com.gg.quiz.model.Question;
import com.gg.quiz.model.QuizResult;
import com.gg.quiz.strategy.QuestionSelector;
import com.gg.quiz.strategy.ScoringStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuizService {

    private final AttemptDao attemptDao;
    private final Map<String, QuestionSelector> selectors;
    private final Map<String, ScoringStrategy> scorers;

    @Value("${quiz.questionCount}")
    private int questionCount;

    // Bean name of the active scoring strategy. Optional property; defaults to simpleScoring.
    @Value("${quiz.scoring:simpleScoring}")
    private String scoringName;

    // Spring injects ALL beans of each type into these maps, keyed by bean name.
    public QuizService(AttemptDao attemptDao,
                       Map<String, QuestionSelector> selectors,
                       Map<String, ScoringStrategy> scorers) {
        this.attemptDao = attemptDao;
        this.selectors = selectors;
        this.scorers = scorers;
    }

    public List<Question> startQuiz(String subject, String selectorName, int studentId) {
        QuestionSelector selector = selectors.getOrDefault(selectorName, selectors.get("randomSelector"));
        List<Question> questions = selector.select(subject, questionCount, studentId);
        if (questions.isEmpty()) {
            throw new QuestionNotFoundException("No questions available for subject: " + subject);
        }
        return questions;
    }

    public QuizResult submitQuiz(int studentId, String subject, List<Question> questions,
                                 Map<Integer, String> givenAnswers, int timeTakenSec) {
        List<AttemptAnswer> answers = new ArrayList<>();
        Map<String, Integer> correctPerSubject = new HashMap<>();
        int correct = 0;

        for (Question q : questions) {
            String given = givenAnswers.getOrDefault(q.getId(), "");
            boolean isCorrect = q.getCorrectAnswer().trim().equalsIgnoreCase(given.trim());
            answers.add(new AttemptAnswer(0, 0, q.getId(), given, isCorrect));
            if (isCorrect) {
                correct++;
                correctPerSubject.merge(q.getSubject(), 1, Integer::sum);
            }
        }

        ScoringStrategy scorer = scorers.getOrDefault(scoringName, scorers.get("simpleScoring"));
        double score = scorer.calculate(answers, timeTakenSec);

        int attemptId = attemptDao.saveAttempt(
                new Attempt(0, studentId, subject, score, timeTakenSec, LocalDateTime.now()));
        attemptDao.saveAnswers(attemptId, answers);

        return new QuizResult(score, correct, questions.size() - correct, correctPerSubject);
    }
}
