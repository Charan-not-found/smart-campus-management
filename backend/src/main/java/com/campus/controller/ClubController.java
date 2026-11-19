package com.campus.controller;

import com.campus.model.Club;
import com.campus.repository.ClubRepository;
import com.campus.repository.FacultyRepository;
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
@RequestMapping("/api/clubs")
public class ClubController extends ControllerSupport {

    private static final Set<String> STATUSES = Set.of("Active", "Inactive");

    private final ClubRepository clubRepository;
    private final FacultyRepository facultyRepository;

    public ClubController(
            ClubRepository clubRepository,
            FacultyRepository facultyRepository) {
        this.clubRepository = clubRepository;
        this.facultyRepository = facultyRepository;
    }

    @GetMapping
    public List<Club> getClubs() {
        return clubRepository.findAll();
    }

    @GetMapping("/{clubId}")
    public Club getClub(@PathVariable Long clubId) {
        return require(clubRepository, clubId, "Club");
    }

    @PostMapping
    public ResponseEntity<Club> createClub(@RequestBody Club club) {
        club.setClubId(null);
        validate(club);
        if (club.getStatus() == null) {
            club.setStatus("Active");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(clubRepository.save(club));
    }

    @PutMapping("/{clubId}")
    public Club replaceClub(@PathVariable Long clubId, @RequestBody Club club) {
        require(clubRepository, clubId, "Club");
        club.setClubId(clubId);
        validate(club);
        if (club.getStatus() == null) {
            club.setStatus("Active");
        }
        return clubRepository.save(club);
    }

    @PatchMapping("/{clubId}/status")
    public Club updateClubStatus(
            @PathVariable Long clubId,
            @RequestBody Map<String, String> body) {
        Club club = require(clubRepository, clubId, "Club");
        InputValidator.oneOf(body.get("status"), "status", STATUSES);
        club.setStatus(body.get("status"));
        return clubRepository.save(club);
    }

    @DeleteMapping("/{clubId}")
    public ResponseEntity<Void> deleteClub(@PathVariable Long clubId) {
        Club club = require(clubRepository, clubId, "Club");
        clubRepository.delete(club);
        return ResponseEntity.noContent().build();
    }

    private void validate(Club club) {
        InputValidator.required(club.getClubName(), "clubName", 100);
        InputValidator.required(club.getClubCategory(), "clubCategory", 50);
        InputValidator.optional(club.getDescription(), "description", 255);
        if (club.getFacultyCoordinatorId() != null
                && !facultyRepository.existsById(club.getFacultyCoordinatorId())) {
            throw new IllegalArgumentException("facultyCoordinatorId does not exist.");
        }
        if (club.getStatus() != null) {
            InputValidator.oneOf(club.getStatus(), "status", STATUSES);
        }
    }
}
