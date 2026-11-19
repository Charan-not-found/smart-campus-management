package com.campus.controller;

import com.campus.model.ClubMemberId;
import com.campus.model.ClubMembersDetails;
import com.campus.repository.ClubMembersDetailsRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/club-memberships/details")
public class ClubMembersDetailsController extends ControllerSupport {

    private final ClubMembersDetailsRepository detailsRepository;

    public ClubMembersDetailsController(ClubMembersDetailsRepository detailsRepository) {
        this.detailsRepository = detailsRepository;
    }

    @GetMapping
    public List<ClubMembersDetails> getMembershipDetails() {
        return detailsRepository.findAll();
    }

    @GetMapping("/{clubId}/{usn}")
    public ClubMembersDetails getMembershipDetails(
            @PathVariable Long clubId,
            @PathVariable String usn) {
        return require(detailsRepository, new ClubMemberId(clubId, usn), "Club membership details");
    }
}
