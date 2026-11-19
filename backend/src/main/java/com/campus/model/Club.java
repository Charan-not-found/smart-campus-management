package com.campus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "clubs")
public class Club {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "club_id")
    private Long clubId;

    @Column(name = "club_name", nullable = false, unique = true, length = 100)
    private String clubName;

    @Column(name = "club_category", nullable = false, length = 50)
    private String clubCategory;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "faculty_coordinator_id")
    private Long facultyCoordinatorId;

    @Column(name = "established_date")
    private LocalDate establishedDate;

    @Column(name = "status", nullable = false, length = 8)
    private String status;

    public Club() {
    }

    public Long getClubId() {
        return clubId;
    }

    public void setClubId(Long clubId) {
        this.clubId = clubId;
    }

    public String getClubName() {
        return clubName;
    }

    public void setClubName(String clubName) {
        this.clubName = clubName;
    }

    public String getClubCategory() {
        return clubCategory;
    }

    public void setClubCategory(String clubCategory) {
        this.clubCategory = clubCategory;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getFacultyCoordinatorId() {
        return facultyCoordinatorId;
    }

    public void setFacultyCoordinatorId(Long facultyCoordinatorId) {
        this.facultyCoordinatorId = facultyCoordinatorId;
    }

    public LocalDate getEstablishedDate() {
        return establishedDate;
    }

    public void setEstablishedDate(LocalDate establishedDate) {
        this.establishedDate = establishedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
