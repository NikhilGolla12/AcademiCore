package com.example.demo.service;

import com.example.demo.model.Course;
import com.example.demo.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {
    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Course addCourse(Course course) {
        List<Course> existing = courseRepository.findAll();
        for (Course c : existing) {
            if (c.getName().equalsIgnoreCase(course.getName())) {
                throw new IllegalArgumentException("Course already exists with the same name.");
            }
        }
        return courseRepository.save(course);
    }

    public Course getCourseById(Integer id) {
        return courseRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Course not found"));
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public void deleteCourseById(Integer id) {
        if (!courseRepository.existsById(id)) {
            throw new IllegalArgumentException("Cannot delete. Course ID not found.");
        }
        courseRepository.deleteById(id);
    }
}
