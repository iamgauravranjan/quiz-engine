package com.gg.quiz.strategy;

import com.gg.quiz.dao.QuestionDao;
import com.gg.quiz.model.Question;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class DifficultyBasedSelector implements QuestionSelector {

    private final QuestionDao questionDao;

    public DifficultyBasedSelector(QuestionDao questionDao) {
        this.questionDao = questionDao;
    }

    @Override
    public List<Question> select(String subject, int count, int studentId) {
        List<List<Question>> buckets = new ArrayList<>();
        for (String difficulty : List.of("EASY", "MEDIUM", "HARD")) {
            List<Question> list = new ArrayList<>(questionDao.findBySubjectAndDifficulty(subject, difficulty));
            Collections.shuffle(list);
            buckets.add(list);
        }

        List<Question> result = new ArrayList<>();
        int round = 0;
        boolean added = true;
        while (result.size() < count && added) {
            added = false;
            for (List<Question> bucket : buckets) {
                if (round < bucket.size() && result.size() < count) {
                    result.add(bucket.get(round));
                    added = true;
                }
            }
            round++;
        }
        return result;
    }
}
