package com.campus.controller;

import com.campus.exception.NotFoundException;
import com.campus.exception.ConflictException;
import com.campus.model.ClubMember;
import com.campus.model.ClubMemberId;
import com.campus.repository.ClubMemberRepository;
import com.campus.repository.ClubRepository;
import com.campus.repository.StudentRepository;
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
import java.util.Set;

@RestController
public class ClubMemberController extends ControllerSupport {

    private static final Set<String> STATUSES =
            Set.of("Active", "Inactive", "Suspended");

    private final ClubMemberRepository clubMemberRepository;
    private final ClubRepository clubRepository;
    private final StudentRepository studentRepository;

    public ClubMemberController(
            ClubMemberRepository clubMemberRepository,
            ClubRepository clubRepository,
            StudentRepository studentRepository) {
        this.clubMemberRepository = clubMemberRepository;
        this.clubRepository = clubRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/api/club-memberships")
    public List<ClubMember> getMemberships() {
        return clubMemberRepository.findAll();
    }

    @GetMapping("/api/clubs/{clubId}/members")
    public List<ClubMember> getClubMembers(@PathVariable Long clubId) {
        require(clubRepository, clubId, "Club");
        return clubMemberRepository.findAllByClubId(clubId);
    }

    @PostMapping("/api/clubs/{clubId}/members")
    public ResponseEntity<ClubMember> addMember(
            @PathVariable Long clubId,
            @RequestBody ClubMember member) {
        require(clubRepository, clubId, "Club");
        member.setClubId(clubId);
        validate(member);
        ClubMemberId id = new ClubMemberId(clubId, member.getUsn());
        if (clubMemberRepository.existsById(id)) {
            throw new ConflictException("Student is already a member of this club.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(clubMemberRepository.save(member));
    }

    @GetMapping("/api/clubs/{clubId}/members/{usn}")
    public ClubMember getMember(
            @PathVariable Long clubId,
            @PathVariable String usn) {
        return requireMember(clubId, usn);
    }

    @PutMapping("/api/clubs/{clubId}/members/{usn}")
    public ClubMember updateMember(
            @PathVariable Long clubId,
            @PathVariable String usn,
            @RequestBody ClubMember member) {
        requireMember(clubId, usn);
        member.setClubId(clubId);
        member.setUsn(usn);
        validate(member);
        return clubMemberRepository.save(member);
    }

    @DeleteMapping("/api/clubs/{clubId}/members/{usn}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long clubId,
            @PathVariable String usn) {
        clubMemberRepository.delete(requireMember(clubId, usn));
        return ResponseEntity.noContent().build();
    }

    private ClubMember requireMember(Long clubId, String usn) {
        ClubMemberId id = new ClubMemberId(clubId, usn);
        return clubMemberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Club membership not found."));
    }

    private void validate(ClubMember member) {
        InputValidator.required(member.getUsn(), "usn", 12);
        InputValidator.required(member.getRole(), "role", 50);
        InputValidator.optional(member.getResponsibilities(), "responsibilities", 255);
        if (member.getMembershipStatus() == null) {
            member.setMembershipStatus("Active");
        } else {
            InputValidator.oneOf(member.getMembershipStatus(), "membershipStatus", STATUSES);
        }
        if (!studentRepository.existsById(member.getUsn())) {
            throw new IllegalArgumentException("usn does not identify an existing student.");
        }
    }
}
