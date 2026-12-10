package com.gg.quiz.ui;

import com.gg.quiz.model.Attempt;
import com.gg.quiz.model.Question;
import com.gg.quiz.model.QuizResult;
import com.gg.quiz.model.Student;
import com.gg.quiz.service.AnalyticsService;
import com.gg.quiz.service.QuestionService;
import com.gg.quiz.service.QuizService;
import com.gg.quiz.service.StudentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

@Component
public class StudentMenu {

    private final StudentService studentService;
    private final QuizService quizService;
    private final AnalyticsService analyticsService;
    private final QuestionService questionService;

    @Value("${quiz.timeLimitSec}")
    private int timeLimitSec;

    public StudentMenu(StudentService studentService, QuizService quizService,
                       AnalyticsService analyticsService, QuestionService questionService) {
        this.studentService = studentService;
        this.quizService = quizService;
        this.analyticsService = analyticsService;
        this.questionService = questionService;
    }

    public void run(Scanner sc) {
        Student student = authenticate(sc);
        if (student == null) {
            return;
        }
        System.out.println("\nWelcome, " + student.getName() + "!");

        while (true) {
            System.out.println("\n--- STUDENT MENU ---");
            System.out.println("1. Take a quiz");
            System.out.println("2. My attempt history");
            System.out.println("3. Leaderboard");
            System.out.println("4. My topic accuracy and weak topics");
            System.out.println("0. Logout");
            int choice = Input.readInt(sc, "Choose: ");

            try {
                switch (choice) {
                    case 1 -> takeQuiz(sc, student);
                    case 2 -> showHistory(student);
                    case 3 -> showLeaderboard();
                    case 4 -> showAccuracy(student);
                    case 0 -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private Student authenticate(Scanner sc) {
        System.out.println("\n1. Login");
        System.out.println("2. Register");
        System.out.println("0. Back");
        int choice = Input.readInt(sc, "Choose: ");

        try {
            if (choice == 1) {
                String email = Input.readLine(sc, "Email: ");
                return studentService.login(email);
            }
            if (choice == 2) {
                String name = Input.readLine(sc, "Name: ");
                String email = Input.readLine(sc, "Email: ");
                return studentService.register(name, email);
            }
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    private void takeQuiz(Scanner sc, Student student) {
        List<String> subjects = questionService.subjects();
        System.out.println("Available subjects: " + subjects);
        String typed = Input.readLine(sc, "Subject: ");
        String subject = subjects.stream()
                .filter(s -> s.equalsIgnoreCase(typed))
                .findFirst()
                .orElse(null);
        if (subject == null) {
            System.out.println("No such subject.");
            return;
        }

        System.out.println("Question selection:");
        System.out.println("1. Random");
        System.out.println("2. Mixed difficulty");
        System.out.println("3. Weak topics (based on your past attempts)");
        int mode = Input.readInt(sc, "Choose: ");
        String selectorName = switch (mode) {
            case 2 -> "difficultyBasedSelector";
            case 3 -> "weakTopicSelector";
            default -> "randomSelector";
        };
        String attemptSubject = (mode == 3) ? "Weak Topics" : subject;

        List<Question> questions = quizService.startQuiz(subject, selectorName, student.getId());
        Map<Integer, String> given = new HashMap<>();

        System.out.println("\nQuiz started: " + questions.size() + " questions, time limit "
                + timeLimitSec + " sec.");
        long start = System.currentTimeMillis();

        for (int i = 0; i < questions.size(); i++) {
            if ((System.currentTimeMillis() - start) / 1000 >= timeLimitSec) {
                System.out.println("\nTime's up! Remaining questions are marked unanswered.");
                break;
            }
            Question q = questions.get(i);
            System.out.println("\nQ" + (i + 1) + "/" + questions.size()
                    + " [" + q.getSubject() + " | " + q.getDifficulty() + "]");
            System.out.println(q.getQuestionText());

            List<String> options = q.getOptionList();
            for (int j = 0; j < options.size(); j++) {
                System.out.println((j + 1) + ". " + options.get(j).trim());
            }

            String answer = Input.readLine(sc, "Your answer: ");
            given.put(q.getId(), resolve(answer, options));
        }

        int taken = (int) ((System.currentTimeMillis() - start) / 1000);
        QuizResult result = quizService.submitQuiz(student.getId(), attemptSubject, questions, given, taken);

        System.out.println("\n===== RESULT =====");
        System.out.println("Score   : " + result.getScore());
        System.out.println("Correct : " + result.getCorrect());
        System.out.println("Wrong   : " + result.getWrong());
        System.out.println("Time    : " + taken + " sec");
        System.out.println("Correct per subject: " + result.getCorrectPerSubject());
    }

    /** If the student typed an option number, convert it to the option text. */
    private String resolve(String answer, List<String> options) {
        try {
            int n = Integer.parseInt(answer.trim());
            if (n >= 1 && n <= options.size()) {
                return options.get(n - 1).trim();
            }
        } catch (NumberFormatException ignored) {
            // not a number, use the typed text as the answer
        }
        return answer;
    }

    private void showHistory(Student student) {
        List<Attempt> attempts = analyticsService.history(student.getId());
        if (attempts.isEmpty()) {
            System.out.println("No attempts yet.");
            return;
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        for (Attempt a : attempts) {
            System.out.printf("%s | %s | score %.2f | %d sec%n",
                    a.getDateTime().format(fmt), a.getSubject(), a.getScore(), a.getTimeTakenSec());
        }
    }

    private void showLeaderboard() {
        List<Map<String, Object>> rows = analyticsService.leaderboard();
        if (rows.isEmpty()) {
            System.out.println("No attempts yet.");
            return;
        }
        int rank = 1;
        for (Map<String, Object> row : rows) {
            System.out.printf("%d. %s | best %s | attempts %s%n",
                    rank++, row.get("name"), row.get("best_score"), row.get("attempts"));
        }
    }

    private void showAccuracy(Student student) {
        List<Map<String, Object>> rows = analyticsService.topicAccuracy(student.getId());
        if (rows.isEmpty()) {
            System.out.println("Take a quiz first to see your accuracy.");
            return;
        }
        for (Map<String, Object> row : rows) {
            System.out.printf("%s: %.0f%% (%s of %s correct)%n",
                    row.get("subject"), analyticsService.accuracyOf(row) * 100,
                    row.get("correct"), row.get("total"));
        }
        List<String> weak = analyticsService.weakTopics(student.getId());
        System.out.println(weak.isEmpty()
                ? "No weak topics. Good work!"
                : "Weak topics (below 70%): " + weak);
    }
}
