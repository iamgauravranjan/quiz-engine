package com.gg.quiz.strategy;

import com.gg.quiz.dao.QuestionDao;
import com.gg.quiz.model.Question;
import com.gg.quiz.service.AnalyticsService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class WeakTopicSelector implements QuestionSelector {

    private final QuestionDao questionDao;
    private final AnalyticsService analyticsService;

    public WeakTopicSelector(QuestionDao questionDao, AnalyticsService analyticsService) {
        this.questionDao = questionDao;
        this.analyticsService = analyticsService;
    }

    @Override
    public List<Question> select(String subject, int count, int studentId) {
        List<String> weakTopics = analyticsService.weakTopics(studentId);
        List<Question> pool = new ArrayList<>();

        if (weakTopics.isEmpty()) {
            pool.addAll(questionDao.findBySubject(subject));
        } else {
            for (String topic : weakTopics) {
                pool.addAll(questionDao.findBySubject(topic));
            }
        }

        Collections.shuffle(pool);
        return new ArrayList<>(pool.subList(0, Math.min(count, pool.size())));
    }
}
