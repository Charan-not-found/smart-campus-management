package com.campus.repository;

import com.campus.model.ClubMemberId;
import com.campus.model.ClubMembersDetails;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClubMembersDetailsRepository
        extends JpaRepository<ClubMembersDetails, ClubMemberId> {
}
