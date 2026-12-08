package com.gg.quiz.ui;

import com.gg.quiz.config.AppConfig;
import com.gg.quiz.dao.AttemptDao;
import com.gg.quiz.dao.QuestionDao;
import com.gg.quiz.dao.StudentDao;
import com.gg.quiz.model.Attempt;
import com.gg.quiz.model.AttemptAnswer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDateTime;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(AppConfig.class)) {

            // QuestionDao test
            QuestionDao dao = ctx.getBean(QuestionDao.class);
            System.out.println("Total questions: " + dao.count());

            // StudentDao test
            StudentDao sdao = ctx.getBean(StudentDao.class);
            if (sdao.findByEmail("test@gmail.com") == null) {
                sdao.add("Test Student", "test@gmail.com");
            }
            System.out.println(sdao.findByEmail("test@gmail.com"));

            // AttemptDao test
            AttemptDao adao = ctx.getBean(AttemptDao.class);
            int studentId = sdao.findByEmail("test@gmail.com").getId();

            int attemptId = adao.saveAttempt(new Attempt(0, studentId, "Java", 2.0, 45, LocalDateTime.now()));
            adao.saveAnswers(attemptId, List.of(
                    new AttemptAnswer(0, attemptId, 1, "extends", true),
                    new AttemptAnswer(0, attemptId, 2, "True", false)));

            System.out.println("History: " + adao.findByStudent(studentId));
            System.out.println("Leaderboard: " + adao.getLeaderboard());
            System.out.println("Accuracy: " + adao.getTopicAccuracy(studentId));
        }
    }
}