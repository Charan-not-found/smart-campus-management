package com.campus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Immutable
@Table(name = "resource_booking_details")
public class ResourceBookingDetails {

    @Id
    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "booked_by", length = 7)
    private String bookedBy;

    @Column(name = "faculty_name", length = 100)
    private String facultyName;

    @Column(name = "club_name", length = 100)
    private String clubName;

    @Column(name = "usn", length = 12)
    private String usn;

    @Column(name = "student_name", length = 100)
    private String studentName;

    @Column(name = "resource_type", length = 9)
    private String resourceType;

    @Column(name = "room_number", length = 20)
    private String roomNumber;

    @Column(name = "building_name", length = 12)
    private String buildingName;

    @Column(name = "floor_number")
    private Integer floorNumber;

    @Column(name = "equipment_id")
    private Long equipmentId;

    @Column(name = "booking_date")
    private LocalDate bookingDate;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "purpose", length = 255)
    private String purpose;

    @Column(name = "booking_status", length = 9)
    private String bookingStatus;

    protected ResourceBookingDetails() {
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getBookedBy() {
        return bookedBy;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public String getClubName() {
        return clubName;
    }

    public String getUsn() {
        return usn;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public Integer getFloorNumber() {
        return floorNumber;
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }
}
