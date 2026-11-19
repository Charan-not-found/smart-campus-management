package com.campus.controller;

import com.campus.model.Classroom;
import com.campus.model.ClassroomId;
import com.campus.repository.ClassroomRepository;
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
@RequestMapping("/api/classrooms")
public class ClassroomController extends ControllerSupport {

    private static final Set<String> BUILDINGS = Set.of("Old Building", "New Building");
    private static final Set<String> STATUSES =
            Set.of("Available", "Unavailable", "Maintenance");

    private final ClassroomRepository classroomRepository;

    public ClassroomController(ClassroomRepository classroomRepository) {
        this.classroomRepository = classroomRepository;
    }

    @GetMapping
    public List<Classroom> getClassrooms() {
        return classroomRepository.findAll();
    }

    @GetMapping("/{buildingName}/{floorNumber}/{roomNumber}")
    public Classroom getClassroom(
            @PathVariable String buildingName,
            @PathVariable Integer floorNumber,
            @PathVariable String roomNumber) {
        return require(classroomRepository, id(roomNumber, buildingName, floorNumber), "Classroom");
    }

    @PostMapping
    public ResponseEntity<Classroom> createClassroom(@RequestBody Classroom classroom) {
        validate(classroom);
        return ResponseEntity.status(HttpStatus.CREATED).body(classroomRepository.save(classroom));
    }

    @PutMapping("/{buildingName}/{floorNumber}/{roomNumber}")
    public Classroom replaceClassroom(
            @PathVariable String buildingName,
            @PathVariable Integer floorNumber,
            @PathVariable String roomNumber,
            @RequestBody Classroom classroom) {
        ClassroomId id = id(roomNumber, buildingName, floorNumber);
        require(classroomRepository, id, "Classroom");
        classroom.setBuildingName(buildingName);
        classroom.setFloorNumber(floorNumber);
        classroom.setRoomNumber(roomNumber);
        validate(classroom);
        return classroomRepository.save(classroom);
    }

    @PatchMapping("/{buildingName}/{floorNumber}/{roomNumber}/status")
    public Classroom updateStatus(
            @PathVariable String buildingName,
            @PathVariable Integer floorNumber,
            @PathVariable String roomNumber,
            @RequestBody Map<String, String> body) {
        Classroom classroom = require(
                classroomRepository, id(roomNumber, buildingName, floorNumber), "Classroom");
        InputValidator.oneOf(body.get("status"), "status", STATUSES);
        classroom.setStatus(body.get("status"));
        return classroomRepository.save(classroom);
    }

    @DeleteMapping("/{buildingName}/{floorNumber}/{roomNumber}")
    public ResponseEntity<Void> deleteClassroom(
            @PathVariable String buildingName,
            @PathVariable Integer floorNumber,
            @PathVariable String roomNumber) {
        Classroom classroom = require(
                classroomRepository, id(roomNumber, buildingName, floorNumber), "Classroom");
        classroomRepository.delete(classroom);
        return ResponseEntity.noContent().build();
    }

    private ClassroomId id(String roomNumber, String buildingName, Integer floorNumber) {
        return new ClassroomId(roomNumber, buildingName, floorNumber);
    }

    private void validate(Classroom classroom) {
        InputValidator.required(classroom.getRoomNumber(), "roomNumber", 20);
        InputValidator.oneOf(classroom.getBuildingName(), "buildingName", BUILDINGS);
        InputValidator.nonNegative(classroom.getFloorNumber(), "floorNumber");
        InputValidator.positive(classroom.getCapacity(), "capacity");
        InputValidator.required(classroom.getRoomType(), "roomType", 50);
        InputValidator.optional(classroom.getDescription(), "description", 255);
        if (classroom.getStatus() == null) {
            classroom.setStatus("Available");
        } else {
            InputValidator.oneOf(classroom.getStatus(), "status", STATUSES);
        }
    }
}
