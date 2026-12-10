package com.gg.quiz.service;

import com.gg.quiz.dao.StudentDao;
import com.gg.quiz.exception.StudentNotFoundException;
import com.gg.quiz.model.Student;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentDao studentDao;

    public StudentService(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    public Student register(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        String cleanEmail = email.trim().toLowerCase();
        if (studentDao.findByEmail(cleanEmail) != null) {
            throw new IllegalArgumentException("This email is already registered. Please log in.");
        }
        int id = studentDao.add(name.trim(), cleanEmail);
        return studentDao.findById(id);
    }

    public Student login(String email) {
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        Student student = studentDao.findByEmail(cleanEmail);
        if (student == null) {
            throw new StudentNotFoundException(cleanEmail);
        }
        return student;
    }
}
