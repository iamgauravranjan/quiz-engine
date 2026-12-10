package com.gg.quiz.service;

import com.gg.quiz.dao.QuestionDao;
import com.gg.quiz.exception.QuestionNotFoundException;
import com.gg.quiz.model.Difficulty;
import com.gg.quiz.model.Question;
import com.gg.quiz.model.QuestionType;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class QuestionService implements InitializingBean {

    private final QuestionDao questionDao;

    public QuestionService(QuestionDao questionDao) {
        this.questionDao = questionDao;
    }

    /** Runs once after Spring creates this bean: seeds sample questions if the table is empty. */
    @Override
    public void afterPropertiesSet() {
        if (questionDao.count() > 0) {
            return;
        }
        seed("Java", "EASY", "MCQ", "Which keyword is used to inherit a class?", "extends,implements,inherits,super", "extends");
        seed("Java", "EASY", "TRUE_FALSE", "Java supports multiple inheritance using classes.", "True,False", "False");
        seed("Java", "MEDIUM", "MCQ", "Which collection does not allow duplicates?", "List,Set,ArrayList,Vector", "Set");
        seed("Java", "HARD", "MCQ", "Which interface does a lambda expression implement?", "Functional interface,Marker interface,Abstract class,Enum", "Functional interface");
        seed("Spring", "EASY", "MCQ", "Default bean scope in Spring?", "singleton,prototype,request,session", "singleton");
        seed("Spring", "MEDIUM", "FILL_BLANK", "The annotation used to inject a bean automatically is @______.", "", "Autowired");
        seed("Spring", "MEDIUM", "TRUE_FALSE", "@Component marks a class as a Spring-managed bean.", "True,False", "True");
        seed("SQL", "EASY", "MCQ", "Which clause filters grouped rows?", "WHERE,HAVING,ORDER BY,LIMIT", "HAVING");
        seed("SQL", "MEDIUM", "MCQ", "Which join returns only matching rows from both tables?", "INNER JOIN,LEFT JOIN,RIGHT JOIN,CROSS JOIN", "INNER JOIN");
        seed("SQL", "HARD", "FILL_BLANK", "The keyword used to remove duplicate rows in a SELECT is ______.", "", "DISTINCT");
    }

    private void seed(String subject, String difficulty, String type, String text, String options, String answer) {
        questionDao.add(new Question(0, subject, difficulty, type, text, options, answer));
    }

    public void add(String subject, String difficulty, String type, String text, String options, String correct) {
        questionDao.add(build(0, subject, difficulty, type, text, options, correct));
    }

    public void update(int id, String subject, String difficulty, String type, String text, String options, String correct) {
        get(id);
        questionDao.update(build(id, subject, difficulty, type, text, options, correct));
    }

    public void delete(int id) {
        get(id);
        questionDao.delete(id);
    }

    public Question get(int id) {
        Question q = questionDao.findById(id);
        if (q == null) {
            throw new QuestionNotFoundException(id);
        }
        return q;
    }

    public List<Question> list() {
        return questionDao.findAll();
    }

    public List<String> subjects() {
        return questionDao.findAllSubjects();
    }

    private Question build(int id, String subject, String difficulty, String type,
                           String text, String options, String correct) {
        if (isBlank(subject) || isBlank(difficulty) || isBlank(type) || isBlank(text) || isBlank(correct)) {
            throw new IllegalArgumentException("Subject, difficulty, type, question text and correct answer are required.");
        }

        Difficulty d;
        QuestionType t;
        try {
            d = Difficulty.valueOf(difficulty.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Difficulty must be EASY, MEDIUM or HARD.");
        }
        try {
            t = QuestionType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Type must be MCQ, TRUE_FALSE or FILL_BLANK.");
        }

        String cleanCorrect = correct.trim();
        String cleanOptions = "";

        if (t == QuestionType.TRUE_FALSE) {
            if (!cleanCorrect.equalsIgnoreCase("true") && !cleanCorrect.equalsIgnoreCase("false")) {
                throw new IllegalArgumentException("For TRUE_FALSE the correct answer must be True or False.");
            }
            cleanOptions = "True,False";
        } else if (t == QuestionType.MCQ) {
            List<String> list = Arrays.stream(options == null ? new String[0] : options.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
            if (list.size() < 2) {
                throw new IllegalArgumentException("An MCQ needs at least 2 options (comma separated).");
            }
            boolean found = list.stream().anyMatch(o -> o.equalsIgnoreCase(cleanCorrect));
            if (!found) {
                throw new IllegalArgumentException("The correct answer must match one of the options.");
            }
            cleanOptions = String.join(",", list);
        }

        return new Question(id, subject.trim(), d.name(), t.name(), text.trim(), cleanOptions, cleanCorrect);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
