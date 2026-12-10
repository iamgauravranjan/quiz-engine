package com.gg.quiz.strategy;

import com.gg.quiz.dao.QuestionDao;
import com.gg.quiz.model.Question;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@Primary
public class RandomSelector implements QuestionSelector {

    private final QuestionDao questionDao;

    public RandomSelector(QuestionDao questionDao) {
        this.questionDao = questionDao;
    }

    @Override
    public List<Question> select(String subject, int count, int studentId) {
        List<Question> pool = new ArrayList<>(questionDao.findBySubject(subject));
        Collections.shuffle(pool);
        return new ArrayList<>(pool.subList(0, Math.min(count, pool.size())));
    }
}
