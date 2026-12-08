package com.gg.quiz.dao;

import com.gg.quiz.model.Question;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class QuestionDao {

    private final JdbcTemplate jdbc;

    public QuestionDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Question> mapper = (rs, rowNum) -> new Question(
            rs.getInt("id"),
            rs.getString("subject"),
            rs.getString("difficulty"),
            rs.getString("type"),
            rs.getString("question_text"),
            rs.getString("options"),
            rs.getString("correct_answer"));

    public int add(Question q) {
        return jdbc.update(
                "INSERT INTO questions (subject, difficulty, type, question_text, options, correct_answer) VALUES (?,?,?,?,?,?)",
                q.getSubject(), q.getDifficulty(), q.getType(),
                q.getQuestionText(), q.getOption(), q.getCorrectAnswer());
    }

    public int update(Question q) {
        return jdbc.update(
                "UPDATE questions SET subject=?, difficulty=?, type=?, question_text=?, options=?, correct_answer=? WHERE id=?",
                q.getSubject(), q.getDifficulty(), q.getType(),
                q.getQuestionText(), q.getOption(), q.getCorrectAnswer(), q.getId());
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM questions WHERE id=?", id);
    }

    public Question findById(int id) {
        List<Question> list = jdbc.query("SELECT * FROM questions WHERE id=?", mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Question> findAll() {
        return jdbc.query("SELECT * FROM questions", mapper);
    }

    public List<Question> findBySubject(String subject) {
        return jdbc.query("SELECT * FROM questions WHERE subject=?", mapper, subject);
    }

    public List<Question> findBySubjectAndDifficulty(String subject, String difficulty) {
        return jdbc.query("SELECT * FROM questions WHERE subject=? AND difficulty=?", mapper, subject, difficulty);
    }

    public List<String> findAllSubjects() {
        return jdbc.queryForList("SELECT DISTINCT subject FROM questions", String.class);
    }

    public int count() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM questions", Integer.class);
        return n == null ? 0 : n;
    }
}