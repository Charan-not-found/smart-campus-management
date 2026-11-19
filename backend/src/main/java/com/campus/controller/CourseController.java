package com.campus.controller;

import com.campus.model.Course;
import com.campus.repository.CourseRepository;
import com.campus.repository.FacultyRepository;
import com.campus.service.InputValidator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController extends ControllerSupport {

    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;

    public CourseController(
            CourseRepository courseRepository,
            FacultyRepository facultyRepository) {
        this.courseRepository = courseRepository;
        this.facultyRepository = facultyRepository;
    }

    @GetMapping
    public List<Course> getCourses() {
        return courseRepository.findAll();
    }

    @GetMapping("/{courseCode}")
    public Course getCourse(@PathVariable String courseCode) {
        return require(courseRepository, courseCode, "Course");
    }

    @PostMapping
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        validate(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(courseRepository.save(course));
    }

    @PutMapping("/{courseCode}")
    public Course replaceCourse(
            @PathVariable String courseCode,
            @RequestBody Course course) {
        require(courseRepository, courseCode, "Course");
        course.setCourseCode(courseCode);
        validate(course);
        return courseRepository.save(course);
    }

    @DeleteMapping("/{courseCode}")
    public ResponseEntity<Void> deleteCourse(@PathVariable String courseCode) {
        Course course = require(courseRepository, courseCode, "Course");
        courseRepository.delete(course);
        return ResponseEntity.noContent().build();
    }

    private void validate(Course course) {
        InputValidator.required(course.getCourseCode(), "courseCode", 20);
        InputValidator.required(course.getCourseName(), "courseName", 100);
        InputValidator.required(course.getDepartment(), "department", 100);
        InputValidator.positive(course.getCredits(), "credits");
        if (course.getFacultyId() != null
                && !facultyRepository.existsById(course.getFacultyId())) {
            throw new IllegalArgumentException("facultyId does not identify existing faculty.");
        }
    }
}
