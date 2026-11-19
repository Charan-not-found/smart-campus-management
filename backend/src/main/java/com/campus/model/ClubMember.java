package com.campus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "club_members")
@IdClass(ClubMemberId.class)
public class ClubMember {

    @Id
    @Column(name = "club_id")
    private Long clubId;

    @Id
    @Column(name = "usn", length = 12)
    private String usn;

    @Column(name = "role", nullable = false, length = 50)
    private String role;

    @Column(name = "joined_date")
    private LocalDate joinedDate;

    @Column(name = "membership_status", nullable = false, length = 9)
    private String membershipStatus;

    @Column(name = "responsibilities", length = 255)
    private String responsibilities;

    public ClubMember() {
    }

    public Long getClubId() {
        return clubId;
    }

    public void setClubId(Long clubId) {
        this.clubId = clubId;
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = usn;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public void setJoinedDate(LocalDate joinedDate) {
        this.joinedDate = joinedDate;
    }

    public String getMembershipStatus() {
        return membershipStatus;
    }

    public void setMembershipStatus(String membershipStatus) {
        this.membershipStatus = membershipStatus;
    }

    public String getResponsibilities() {
        return responsibilities;
    }

    public void setResponsibilities(String responsibilities) {
        this.responsibilities = responsibilities;
    }
}
