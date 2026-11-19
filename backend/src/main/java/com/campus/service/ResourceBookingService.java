package com.campus.service;

import com.campus.exception.NotFoundException;
import com.campus.exception.ConflictException;
import com.campus.model.ClassroomId;
import com.campus.model.ClubMemberId;
import com.campus.model.ResourceBooking;
import com.campus.repository.ClassroomRepository;
import com.campus.repository.ClubMemberRepository;
import com.campus.repository.EquipmentRepository;
import com.campus.repository.FacultyRepository;
import com.campus.repository.ResourceBookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Service
public class ResourceBookingService {

    private static final Set<String> RESOURCE_TYPES = Set.of("Classroom", "Equipment");
    private static final Set<String> STATUSES =
            Set.of("Pending", "Approved", "Rejected", "Cancelled");
    private static final Set<String> BUILDINGS = Set.of("Old Building", "New Building");

    private final ResourceBookingRepository bookingRepository;
    private final FacultyRepository facultyRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final ClassroomRepository classroomRepository;
    private final EquipmentRepository equipmentRepository;

    public ResourceBookingService(
            ResourceBookingRepository bookingRepository,
            FacultyRepository facultyRepository,
            ClubMemberRepository clubMemberRepository,
            ClassroomRepository classroomRepository,
            EquipmentRepository equipmentRepository) {
        this.bookingRepository = bookingRepository;
        this.facultyRepository = facultyRepository;
        this.clubMemberRepository = clubMemberRepository;
        this.classroomRepository = classroomRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Transactional
    public ResourceBooking create(ResourceBooking booking) {
        booking.setBookingId(null);
        if (booking.getBookingStatus() == null) {
            booking.setBookingStatus("Pending");
        } else if (!booking.getBookingStatus().equals("Pending")) {
            throw new IllegalArgumentException("New bookings must start with Pending status.");
        }
        validate(booking, null);
        return bookingRepository.save(booking);
    }

    @Transactional
    public ResourceBooking replace(Long bookingId, ResourceBooking replacement) {
        ResourceBooking existing = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found."));
        replacement.setBookingId(bookingId);
        if (replacement.getBookingStatus() != null
                && !replacement.getBookingStatus().equals(existing.getBookingStatus())) {
            throw new IllegalArgumentException(
                    "Booking status changes require an authorization policy.");
        }
        replacement.setBookingStatus(existing.getBookingStatus());
        validate(replacement, bookingId);
        return bookingRepository.save(replacement);
    }

    @Transactional
    public void delete(Long bookingId) {
        ResourceBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found."));
        bookingRepository.delete(booking);
    }

    @Transactional(readOnly = true)
    public boolean isAvailable(
            String resourceType,
            String roomNumber,
            String buildingName,
            Integer floorNumber,
            Long equipmentId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime) {
        validateTime(bookingDate, startTime, endTime);
        validateResource(
                resourceType, roomNumber, buildingName, floorNumber, equipmentId);
        return bookingRepository.countOverlappingBookings(
                resourceType,
                roomNumber,
                buildingName,
                floorNumber,
                equipmentId,
                bookingDate,
                startTime,
                endTime,
                null) == 0;
    }

    private void validate(ResourceBooking booking, Long excludedBookingId) {
        if (booking.getBookingDate() == null
                || booking.getStartTime() == null
                || booking.getEndTime() == null) {
            throw new IllegalArgumentException("bookingDate, startTime, and endTime are required.");
        }
        validateTime(booking.getBookingDate(), booking.getStartTime(), booking.getEndTime());
        InputValidator.required(booking.getPurpose(), "purpose", 255);
        InputValidator.oneOf(booking.getBookingStatus(), "bookingStatus", STATUSES);

        boolean facultyOwner = booking.getFacultyId() != null;
        boolean clubOwner = booking.getClubId() != null && booking.getUsn() != null;
        if (facultyOwner == clubOwner
                || (facultyOwner && (booking.getClubId() != null || booking.getUsn() != null))
                || (!facultyOwner && (booking.getClubId() == null || booking.getUsn() == null))) {
            throw new IllegalArgumentException("Specify exactly one valid booking owner.");
        }
        if (facultyOwner && !facultyRepository.existsById(booking.getFacultyId())) {
            throw new IllegalArgumentException("facultyId does not identify existing faculty.");
        }
        if (clubOwner
                && !clubMemberRepository.existsById(
                        new ClubMemberId(booking.getClubId(), booking.getUsn()))) {
            throw new IllegalArgumentException("The student is not a member of the specified club.");
        }

        validateResource(
                booking.getResourceType(),
                booking.getRoomNumber(),
                booking.getBuildingName(),
                booking.getFloorNumber(),
                booking.getEquipmentId());

        if (booking.getBookingStatus().equals("Pending")
                || booking.getBookingStatus().equals("Approved")) {
            long conflicts = bookingRepository.countOverlappingBookings(
                    booking.getResourceType(),
                    booking.getRoomNumber(),
                    booking.getBuildingName(),
                    booking.getFloorNumber(),
                    booking.getEquipmentId(),
                    booking.getBookingDate(),
                    booking.getStartTime(),
                    booking.getEndTime(),
                    excludedBookingId);
            if (conflicts > 0) {
                throw new ConflictException(
                        "Resource is already booked for this time slot.");
            }
        }
    }

    private void validateResource(
            String resourceType,
            String roomNumber,
            String buildingName,
            Integer floorNumber,
            Long equipmentId) {
        InputValidator.oneOf(resourceType, "resourceType", RESOURCE_TYPES);
        if ("Classroom".equals(resourceType)) {
            InputValidator.required(roomNumber, "roomNumber", 20);
            InputValidator.oneOf(buildingName, "buildingName", BUILDINGS);
            InputValidator.nonNegative(floorNumber, "floorNumber");
            if (equipmentId != null) {
                throw new IllegalArgumentException(
                        "equipmentId must be omitted for classroom bookings.");
            }
            if (!classroomRepository.existsById(
                    new ClassroomId(roomNumber, buildingName, floorNumber))) {
                throw new IllegalArgumentException("The specified classroom does not exist.");
            }
        } else {
            if (equipmentId == null) {
                throw new IllegalArgumentException(
                        "equipmentId is required for equipment bookings.");
            }
            if (roomNumber != null || buildingName != null || floorNumber != null) {
                throw new IllegalArgumentException(
                        "Classroom fields must be omitted for equipment bookings.");
            }
            if (!equipmentRepository.existsById(equipmentId)) {
                throw new IllegalArgumentException("equipmentId does not identify equipment.");
            }
        }
    }

    private void validateTime(LocalDate date, LocalTime start, LocalTime end) {
        if (date == null || start == null || end == null) {
            throw new IllegalArgumentException("bookingDate, startTime, and endTime are required.");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("endTime must be later than startTime.");
        }
    }
}
