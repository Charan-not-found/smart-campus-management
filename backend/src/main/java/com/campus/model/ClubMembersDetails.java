package com.campus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.LocalDate;

@Entity
@Immutable
@Table(name = "club_members_details")
@IdClass(ClubMemberId.class)
public class ClubMembersDetails {

    @Id
    @Column(name = "club_id")
    private Long clubId;

    @Id
    @Column(name = "usn", length = 12)
    private String usn;

    @Column(name = "club_name", length = 100)
    private String clubName;

    @Column(name = "student_name", length = 100)
    private String studentName;

    @Column(name = "role", length = 50)
    private String role;

    @Column(name = "joined_date")
    private LocalDate joinedDate;

    @Column(name = "membership_status", length = 9)
    private String membershipStatus;

    @Column(name = "responsibilities", length = 255)
    private String responsibilities;

    protected ClubMembersDetails() {
    }

    public Long getClubId() {
        return clubId;
    }

    public String getUsn() {
        return usn;
    }

    public String getClubName() {
        return clubName;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRole() {
        return role;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public String getMembershipStatus() {
        return membershipStatus;
    }

    public String getResponsibilities() {
        return responsibilities;
    }
}
