package com.gg.quiz.ui;

import com.gg.quiz.exception.QuestionNotFoundException;
import com.gg.quiz.model.Question;
import com.gg.quiz.service.QuestionService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class AdminMenu {

    private final QuestionService questionService;

    public AdminMenu(QuestionService questionService) {
        this.questionService = questionService;
    }

    public void run(Scanner sc) {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Add question");
            System.out.println("2. Edit question");
            System.out.println("3. Delete question");
            System.out.println("4. List questions");
            System.out.println("0. Back");
            int choice = Input.readInt(sc, "Choose: ");

            try {
                switch (choice) {
                    case 1 -> add(sc);
                    case 2 -> edit(sc);
                    case 3 -> delete(sc);
                    case 4 -> list();
                    case 0 -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | QuestionNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void add(Scanner sc) {
        String subject = Input.readLine(sc, "Subject: ");
        String difficulty = Input.readLine(sc, "Difficulty (EASY/MEDIUM/HARD): ");
        String type = Input.readLine(sc, "Type (MCQ/TRUE_FALSE/FILL_BLANK): ");
        String text = Input.readLine(sc, "Question text: ");
        String options = "";
        if (type.equalsIgnoreCase("MCQ")) {
            options = Input.readLine(sc, "Options (comma separated): ");
        }
        String correct = Input.readLine(sc, "Correct answer: ");

        questionService.add(subject, difficulty, type, text, options, correct);
        System.out.println("Question added.");
    }

    private void edit(Scanner sc) {
        int id = Input.readInt(sc, "Question id to edit: ");
        Question q = questionService.get(id);
        System.out.println("Press Enter to keep the current value.");

        String subject = ask(sc, "Subject", q.getSubject());
        String difficulty = ask(sc, "Difficulty", q.getDifficulty());
        String type = ask(sc, "Type", q.getType());
        String text = ask(sc, "Question text", q.getQuestionText());
        String options = "";
        if (type.equalsIgnoreCase("MCQ")) {
            options = ask(sc, "Options", q.getOption());
        }
        String correct = ask(sc, "Correct answer", q.getCorrectAnswer());

        questionService.update(id, subject, difficulty, type, text, options, correct);
        System.out.println("Question updated.");
    }

    private void delete(Scanner sc) {
        int id = Input.readInt(sc, "Question id to delete: ");
        questionService.delete(id);
        System.out.println("Question deleted.");
    }

    private void list() {
        var questions = questionService.list();
        if (questions.isEmpty()) {
            System.out.println("No questions yet.");
            return;
        }
        for (Question q : questions) {
            System.out.printf("[%d] %s | %s | %s | %s%n",
                    q.getId(), q.getSubject(), q.getDifficulty(), q.getType(), q.getQuestionText());
        }
    }

    private String ask(Scanner sc, String label, String current) {
        String value = Input.readLine(sc, label + " [" + current + "]: ");
        return value.isEmpty() ? current : value;
    }
}
