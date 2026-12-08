package com.gg.quiz.dao;

import com.gg.quiz.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class StudentDao {

    private final JdbcTemplate jdbc;

    public StudentDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Student> mapper = (rs, rowNum) -> new Student(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"));

    public int add(String name, String email) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO students (name, email) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, email);
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    public Student findById(int id) {
        List<Student> list = jdbc.query("SELECT * FROM students WHERE id=?", mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public Student findByEmail(String email) {
        List<Student> list = jdbc.query("SELECT * FROM students WHERE email=?", mapper, email);
        return list.isEmpty() ? null : list.get(0);
    }
}