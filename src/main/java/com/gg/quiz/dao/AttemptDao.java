package com.gg.quiz.dao;

import com.gg.quiz.model.Attempt;
import com.gg.quiz.model.AttemptAnswer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Repository
public class AttemptDao {

    private final JdbcTemplate jdbc;

    public AttemptDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Attempt> mapper = (rs, rowNum) -> new Attempt(
            rs.getInt("id"),
            rs.getInt("student_id"),
            rs.getString("subject"),
            rs.getDouble("score"),
            rs.getInt("time_taken_sec"),
            rs.getTimestamp("attempt_date").toLocalDateTime());

    public int saveAttempt(Attempt a) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO attempts (student_id, subject, score, time_taken_sec, attempt_date) VALUES (?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, a.getStudentId());
            ps.setString(2, a.getSubject());
            ps.setDouble(3, a.getScore());
            ps.setInt(4, a.getTimeTakenSec());
            ps.setTimestamp(5, Timestamp.valueOf(a.getDateTime()));
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    public void saveAnswers(int attemptId, List<AttemptAnswer> answers) {
        jdbc.batchUpdate(
                "INSERT INTO attempt_answers (attempt_id, question_id, given_answer, is_correct) VALUES (?,?,?,?)",
                answers, answers.size(), (ps, ans) -> {
                    ps.setInt(1, attemptId);
                    ps.setInt(2, ans.getQuestionId());
                    ps.setString(3, ans.getGivenAnswer());
                    ps.setBoolean(4, ans.isCorrect());
                });
    }

    public List<Attempt> findByStudent(int studentId) {
        return jdbc.query(
                "SELECT * FROM attempts WHERE student_id=? ORDER BY attempt_date DESC", mapper, studentId);
    }

    public List<Map<String, Object>> getLeaderboard() {
        return jdbc.queryForList(
                "SELECT s.name, MAX(a.score) AS best_score, COUNT(*) AS attempts " +
                        "FROM attempts a JOIN students s ON a.student_id = s.id " +
                        "GROUP BY s.id, s.name ORDER BY best_score DESC LIMIT 10");
    }

    public List<Map<String, Object>> getTopicAccuracy(int studentId) {
        return jdbc.queryForList(
                "SELECT q.subject, COUNT(*) AS total, SUM(aa.is_correct) AS correct " +
                        "FROM attempt_answers aa " +
                        "JOIN attempts a ON aa.attempt_id = a.id " +
                        "JOIN questions q ON aa.question_id = q.id " +
                        "WHERE a.student_id = ? GROUP BY q.subject", studentId);
    }
}