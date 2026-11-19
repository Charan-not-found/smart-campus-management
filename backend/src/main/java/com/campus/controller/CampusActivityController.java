package com.campus.controller;

import com.campus.model.CampusActivity;
import com.campus.repository.CampusActivityRepository;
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
@RequestMapping("/api/activities")
public class CampusActivityController extends ControllerSupport {

    private static final Set<String> STATUSES =
            Set.of("Scheduled", "Ongoing", "Completed", "Cancelled");

    private final CampusActivityRepository activityRepository;
    private final StudentRepository studentRepository;

    public CampusActivityController(
            CampusActivityRepository activityRepository,
            StudentRepository studentRepository) {
        this.activityRepository = activityRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public List<CampusActivity> getActivities() {
        return activityRepository.findAll();
    }

    @GetMapping("/{activityId}")
    public CampusActivity getActivity(@PathVariable Long activityId) {
        return require(activityRepository, activityId, "Activity");
    }

    @PostMapping
    public ResponseEntity<CampusActivity> createActivity(
            @RequestBody CampusActivity activity) {
        activity.setActivityId(null);
        validate(activity);
        if (activity.getStatus() == null) {
            activity.setStatus("Scheduled");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(activityRepository.save(activity));
    }

    @PutMapping("/{activityId}")
    public CampusActivity replaceActivity(
            @PathVariable Long activityId,
            @RequestBody CampusActivity activity) {
        require(activityRepository, activityId, "Activity");
        activity.setActivityId(activityId);
        validate(activity);
        if (activity.getStatus() == null) {
            activity.setStatus("Scheduled");
        }
        return activityRepository.save(activity);
    }

    @PatchMapping("/{activityId}/status")
    public CampusActivity updateStatus(
            @PathVariable Long activityId,
            @RequestBody Map<String, String> body) {
        CampusActivity activity = require(activityRepository, activityId, "Activity");
        InputValidator.oneOf(body.get("status"), "status", STATUSES);
        activity.setStatus(body.get("status"));
        return activityRepository.save(activity);
    }

    @DeleteMapping("/{activityId}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long activityId) {
        CampusActivity activity = require(activityRepository, activityId, "Activity");
        activityRepository.delete(activity);
        return ResponseEntity.noContent().build();
    }

    private void validate(CampusActivity activity) {
        InputValidator.required(activity.getActivityName(), "activityName", 100);
        InputValidator.required(activity.getActivityType(), "activityType", 50);
        InputValidator.optional(activity.getDescription(), "description", 255);
        if (activity.getActivityDate() == null
                || activity.getStartTime() == null
                || activity.getEndTime() == null) {
            throw new IllegalArgumentException("activityDate, startTime, and endTime are required.");
        }
        if (!activity.getEndTime().isAfter(activity.getStartTime())) {
            throw new IllegalArgumentException("endTime must be later than startTime.");
        }
        InputValidator.required(activity.getLocation(), "location", 150);
        if (activity.getStatus() != null) {
            InputValidator.oneOf(activity.getStatus(), "status", STATUSES);
        }
        if (activity.getOrganizerUsn() != null
                && !studentRepository.existsById(activity.getOrganizerUsn())) {
            throw new IllegalArgumentException("organizerUsn does not identify a student.");
        }
    }
}
