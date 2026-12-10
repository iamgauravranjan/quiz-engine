package com.gg.quiz.service;

import com.gg.quiz.dao.AttemptDao;
import com.gg.quiz.model.Attempt;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private static final double WEAK_THRESHOLD = 0.70;

    private final AttemptDao attemptDao;

    public AnalyticsService(AttemptDao attemptDao) {
        this.attemptDao = attemptDao;
    }

    public List<Attempt> history(int studentId) {
        return attemptDao.findByStudent(studentId);
    }

    public List<Map<String, Object>> leaderboard() {
        return attemptDao.getLeaderboard();
    }

    public List<Map<String, Object>> topicAccuracy(int studentId) {
        return attemptDao.getTopicAccuracy(studentId);
    }

    /** Subjects where the student's accuracy is below 70%, weakest first. */
    public List<String> weakTopics(int studentId) {
        return attemptDao.getTopicAccuracy(studentId).stream()
                .filter(row -> accuracyOf(row) < WEAK_THRESHOLD)
                .sorted(Comparator.comparingDouble(this::accuracyOf))
                .map(row -> (String) row.get("subject"))
                .toList();
    }

    public double accuracyOf(Map<String, Object> row) {
        double total = ((Number) row.get("total")).doubleValue();
        double correct = ((Number) row.get("correct")).doubleValue();
        return total == 0 ? 0 : correct / total;
    }
}
