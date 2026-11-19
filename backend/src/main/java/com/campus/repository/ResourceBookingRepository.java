package com.campus.repository;

import com.campus.model.ResourceBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;

public interface ResourceBookingRepository extends JpaRepository<ResourceBooking, Long> {

    @Query("""
            select count(b) from ResourceBooking b
            where b.bookingDate = :bookingDate
              and b.bookingStatus in ('Pending', 'Approved')
              and b.startTime < :endTime
              and b.endTime > :startTime
              and (:excludeBookingId is null or b.bookingId <> :excludeBookingId)
              and (
                    (:resourceType = 'Classroom'
                     and b.resourceType = 'Classroom'
                     and b.roomNumber = :roomNumber
                     and b.buildingName = :buildingName
                     and b.floorNumber = :floorNumber)
                    or
                    (:resourceType = 'Equipment'
                     and b.resourceType = 'Equipment'
                     and b.equipmentId = :equipmentId)
              )
            """)
    long countOverlappingBookings(
            @Param("resourceType") String resourceType,
            @Param("roomNumber") String roomNumber,
            @Param("buildingName") String buildingName,
            @Param("floorNumber") Integer floorNumber,
            @Param("equipmentId") Long equipmentId,
            @Param("bookingDate") LocalDate bookingDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludeBookingId") Long excludeBookingId);
}
