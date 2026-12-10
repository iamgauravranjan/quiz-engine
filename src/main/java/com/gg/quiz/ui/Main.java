package com.gg.quiz.ui;

import com.gg.quiz.config.AppConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(AppConfig.class);
             Scanner sc = new Scanner(System.in)) {

            AdminMenu adminMenu = ctx.getBean(AdminMenu.class);
            StudentMenu studentMenu = ctx.getBean(StudentMenu.class);

            while (true) {
                System.out.println("\n===== SMART QUIZ ENGINE =====");
                System.out.println("1. Student");
                System.out.println("2. Admin");
                System.out.println("0. Exit");
                int choice = Input.readInt(sc, "Choose: ");

                switch (choice) {
                    case 1 -> studentMenu.run(sc);
                    case 2 -> adminMenu.run(sc);
                    case 0 -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            }
        }
    }
}
