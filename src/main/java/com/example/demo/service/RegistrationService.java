package com.example.demo.service;

import com.example.demo.model.Registration;
import com.example.demo.model.Student;
import com.example.demo.model.Course;
import com.example.demo.repository.RegistrationRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegistrationService {
    private final RegistrationRepository registrationRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public RegistrationService(RegistrationRepository registrationRepository,
                               StudentRepository studentRepository,
                               CourseRepository courseRepository) {
        this.registrationRepository = registrationRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public Registration registerStudent(Registration registration) {
        @SuppressWarnings("unused")
        Student student = studentRepository.findById(registration.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student ID not found"));
        @SuppressWarnings("unused")
        Course course = courseRepository.findById(registration.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Course ID not found"));

        List<Registration> existingRegs = registrationRepository.findAll();
        for (Registration r : existingRegs) {
            if (r.getStudentId().equals(registration.getStudentId()) &&
                r.getCourseId().equals(registration.getCourseId())) {
                throw new IllegalArgumentException("This student is already registered for the course.");
            }
        }

        return registrationRepository.save(registration);
    }

    public Registration getRegistrationById(Integer id) {
        return registrationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));
    }

    public List<Registration> getAllRegistrations() {
        return registrationRepository.findAll();
    }

    public void deleteRegistrationById(Integer id) {
        if (!registrationRepository.existsById(id)) {
            throw new IllegalArgumentException("Cannot delete. Registration ID not found.");
        }
        registrationRepository.deleteById(id);
    }
}
