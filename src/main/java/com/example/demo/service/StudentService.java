package com.example.demo.service;

import com.example.demo.model.Student;
import com.example.demo.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student addStudent(Student student) {
        List<Student> existing = studentRepository.findAll();
        for (Student s : existing) {
            if (s.getName().equalsIgnoreCase(student.getName()) && s.getAge() == student.getAge()) {
                throw new IllegalArgumentException("Student already exists with same name and age.");
            }
        }
        return studentRepository.save(student);
    }

    public Student getStudentById(Integer id) {
        return studentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Student not found"));
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public void deleteStudentById(Integer id) {
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("Cannot delete. Student ID not found.");
        }
        studentRepository.deleteById(id);
    }
}
