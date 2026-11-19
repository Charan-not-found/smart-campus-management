package com.campus.repository;

import com.campus.model.ClubMember;
import com.campus.model.ClubMemberId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClubMemberRepository extends JpaRepository<ClubMember, ClubMemberId> {

    List<ClubMember> findAllByClubId(Long clubId);

    List<ClubMember> findAllByUsn(String usn);
}
