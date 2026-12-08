package com.gg.quiz.ui;

import com.gg.quiz.config.AppConfig;
import com.gg.quiz.dao.QuestionDao;
import com.gg.quiz.dao.StudentDao;
import com.gg.quiz.model.Question;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

public class Main {
    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(AppConfig.class)) {
            StudentDao sdao = ctx.getBean(StudentDao.class);
            if (sdao.findByEmail("test@gmail.com") == null) {
                int id = sdao.add("Test Student", "test@gmail.com");
                System.out.println("New student id: " + id);
            }
            System.out.println(sdao.findByEmail("test@gmail.com"));

        }
    }
}