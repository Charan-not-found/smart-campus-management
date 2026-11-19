
package com.campus.controller;

import com.campus.model.Student;
import com.campus.model.ClubMember;
import com.campus.repository.ClubMemberRepository;
import com.campus.repository.StudentRepository;
import com.campus.service.InputValidator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/students")
public class StudentController extends ControllerSupport {

    private final StudentRepository studentRepository;
    private final ClubMemberRepository clubMemberRepository;

    public StudentController(
            StudentRepository studentRepository,
            ClubMemberRepository clubMemberRepository) {
        this.studentRepository = studentRepository;
        this.clubMemberRepository = clubMemberRepository;
    }

    @GetMapping
    public List<Student> getStudents() {
        return studentRepository.findAll();
    }

    @GetMapping("/{usn}")
    public Student getStudent(@PathVariable String usn) {
        return require(studentRepository, usn, "Student");
    }

    @GetMapping("/{usn}/clubs")
    public List<ClubMember> getStudentClubs(@PathVariable String usn) {
        require(studentRepository, usn, "Student");
        return clubMemberRepository.findAllByUsn(usn);
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        validate(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(studentRepository.save(student));
    }

    @PutMapping("/{usn}")
    public Student replaceStudent(@PathVariable String usn, @RequestBody Student student) {
        require(studentRepository, usn, "Student");
        student.setUsn(usn);
        validate(student);
        return studentRepository.save(student);
    }

    @PatchMapping("/{usn}")
    public Student patchStudent(
            @PathVariable String usn,
            @RequestBody Map<String, Object> patch) {
        Student student = require(studentRepository, usn, "Student");
        Set<String> allowedFields = Set.of(
                "fullName", "email", "phoneNo", "department", "yearOfStudy");
        if (!allowedFields.containsAll(patch.keySet())) {
            throw new IllegalArgumentException("Request contains an unsupported field.");
        }

        if (patch.containsKey("fullName")) {
            student.setFullName(stringValue(patch.get("fullName"), "fullName"));
        }
        if (patch.containsKey("email")) {
            student.setEmail(stringValue(patch.get("email"), "email"));
        }
        if (patch.containsKey("phoneNo")) {
            student.setPhoneNo(optionalStringValue(patch.get("phoneNo"), "phoneNo"));
        }
        if (patch.containsKey("department")) {
            student.setDepartment(stringValue(patch.get("department"), "department"));
        }
        if (patch.containsKey("yearOfStudy")) {
            Object value = patch.get("yearOfStudy");
            if (value == null) {
                student.setYearOfStudy(null);
            } else if (value instanceof Number number) {
                if (number.doubleValue() != number.intValue()) {
                    throw new IllegalArgumentException("yearOfStudy must be an integer or null.");
                }
                student.setYearOfStudy(number.intValue());
            } else {
                throw new IllegalArgumentException("yearOfStudy must be an integer or null.");
            }
        }

        validate(student);
        return studentRepository.save(student);
    }

    @DeleteMapping("/{usn}")
    public ResponseEntity<Void> deleteStudent(@PathVariable String usn) {
        Student student = require(studentRepository, usn, "Student");
        studentRepository.delete(student);
        return ResponseEntity.noContent().build();
    }

    private void validate(Student student) {
        InputValidator.required(student.getUsn(), "usn", 12);
        InputValidator.required(student.getFullName(), "fullName", 100);
        InputValidator.required(student.getEmail(), "email", 100);
        InputValidator.optional(student.getPhoneNo(), "phoneNo", 15);
        InputValidator.required(student.getDepartment(), "department", 100);
        if (student.getYearOfStudy() != null
                && (student.getYearOfStudy() < 1 || student.getYearOfStudy() > 4)) {
            throw new IllegalArgumentException("yearOfStudy must be between 1 and 4.");
        }
    }

    private String stringValue(Object value, String field) {
        if (value instanceof String text) {
            return text;
        }
        throw new IllegalArgumentException(field + " must be a string.");
    }

    private String optionalStringValue(Object value, String field) {
        if (value == null || value instanceof String) {
            return (String) value;
        }
        throw new IllegalArgumentException(field + " must be a string or null.");
    }
}
