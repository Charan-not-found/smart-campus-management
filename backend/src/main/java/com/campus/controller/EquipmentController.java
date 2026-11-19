package com.campus.controller;

import com.campus.model.ClassroomId;
import com.campus.model.Equipment;
import com.campus.repository.ClassroomRepository;
import com.campus.repository.EquipmentRepository;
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
@RequestMapping("/api/equipment")
public class EquipmentController extends ControllerSupport {

    private static final Set<String> BUILDINGS = Set.of("Old Building", "New Building");
    private static final Set<String> STATUSES =
            Set.of("Available", "In Use", "Maintenance", "Unavailable");

    private final EquipmentRepository equipmentRepository;
    private final ClassroomRepository classroomRepository;

    public EquipmentController(
            EquipmentRepository equipmentRepository,
            ClassroomRepository classroomRepository) {
        this.equipmentRepository = equipmentRepository;
        this.classroomRepository = classroomRepository;
    }

    @GetMapping
    public List<Equipment> getEquipment() {
        return equipmentRepository.findAll();
    }

    @GetMapping("/{equipmentId}")
    public Equipment getEquipment(@PathVariable Long equipmentId) {
        return require(equipmentRepository, equipmentId, "Equipment");
    }

    @PostMapping
    public ResponseEntity<Equipment> addEquipment(@RequestBody Equipment equipment) {
        equipment.setEquipmentId(null);
        validate(equipment);
        if (equipment.getStatus() == null) {
            equipment.setStatus("Available");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentRepository.save(equipment));
    }

    @PutMapping("/{equipmentId}")
    public Equipment replaceEquipment(
            @PathVariable Long equipmentId,
            @RequestBody Equipment equipment) {
        require(equipmentRepository, equipmentId, "Equipment");
        equipment.setEquipmentId(equipmentId);
        validate(equipment);
        if (equipment.getStatus() == null) {
            equipment.setStatus("Available");
        }
        return equipmentRepository.save(equipment);
    }

    @PatchMapping("/{equipmentId}/status")
    public Equipment updateStatus(
            @PathVariable Long equipmentId,
            @RequestBody Map<String, String> body) {
        Equipment equipment = require(equipmentRepository, equipmentId, "Equipment");
        InputValidator.oneOf(body.get("status"), "status", STATUSES);
        equipment.setStatus(body.get("status"));
        return equipmentRepository.save(equipment);
    }

    @DeleteMapping("/{equipmentId}")
    public ResponseEntity<Void> deleteEquipment(@PathVariable Long equipmentId) {
        Equipment equipment = require(equipmentRepository, equipmentId, "Equipment");
        equipmentRepository.delete(equipment);
        return ResponseEntity.noContent().build();
    }

    private void validate(Equipment equipment) {
        InputValidator.required(equipment.getEquipmentName(), "equipmentName", 100);
        InputValidator.required(equipment.getEquipmentType(), "equipmentType", 50);
        InputValidator.oneOf(equipment.getBuildingName(), "buildingName", BUILDINGS);
        InputValidator.required(equipment.getRoomNumber(), "roomNumber", 20);
        InputValidator.nonNegative(equipment.getFloorNumber(), "floorNumber");
        InputValidator.optional(equipment.getDescription(), "description", 255);
        if (equipment.getStatus() != null) {
            InputValidator.oneOf(equipment.getStatus(), "status", STATUSES);
        }
        ClassroomId classroomId = new ClassroomId(
                equipment.getRoomNumber(),
                equipment.getBuildingName(),
                equipment.getFloorNumber());
        if (!classroomRepository.existsById(classroomId)) {
            throw new IllegalArgumentException("The referenced classroom does not exist.");
        }
    }
}
