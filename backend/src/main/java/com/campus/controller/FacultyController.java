package com.campus.controller;

import com.campus.model.Faculty;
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
@RequestMapping("/api/faculty")
public class FacultyController extends ControllerSupport {

    private final FacultyRepository facultyRepository;

    public FacultyController(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    @GetMapping
    public List<Faculty> getFaculty() {
        return facultyRepository.findAll();
    }

    @GetMapping("/{facultyId}")
    public Faculty getFaculty(@PathVariable Long facultyId) {
        return require(facultyRepository, facultyId, "Faculty");
    }

    @PostMapping
    public ResponseEntity<Faculty> createFaculty(@RequestBody Faculty faculty) {
        faculty.setFacultyId(null);
        validate(faculty);
        return ResponseEntity.status(HttpStatus.CREATED).body(facultyRepository.save(faculty));
    }

    @PutMapping("/{facultyId}")
    public Faculty replaceFaculty(
            @PathVariable Long facultyId,
            @RequestBody Faculty faculty) {
        require(facultyRepository, facultyId, "Faculty");
        faculty.setFacultyId(facultyId);
        validate(faculty);
        return facultyRepository.save(faculty);
    }

    @DeleteMapping("/{facultyId}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long facultyId) {
        Faculty faculty = require(facultyRepository, facultyId, "Faculty");
        facultyRepository.delete(faculty);
        return ResponseEntity.noContent().build();
    }

    private void validate(Faculty faculty) {
        InputValidator.required(faculty.getFullName(), "fullName", 100);
        InputValidator.required(faculty.getEmail(), "email", 100);
        InputValidator.optional(faculty.getPhoneNo(), "phoneNo", 15);
        InputValidator.required(faculty.getDepartment(), "department", 100);
        InputValidator.required(faculty.getDesignation(), "designation", 50);
    }
}
