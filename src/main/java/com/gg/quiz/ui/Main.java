package com.gg.quiz.ui;

import com.gg.quiz.config.AppConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

public class Main {
    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(AppConfig.class)) {
            JdbcTemplate jdbc = ctx.getBean(JdbcTemplate.class);
            Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM questions", Integer.class);
            System.out.println("Connected! Questions in DB: " + count);
        }
    }
}