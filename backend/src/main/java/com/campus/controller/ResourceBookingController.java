package com.campus.controller;

import com.campus.model.ResourceBooking;
import com.campus.model.ResourceBookingDetails;
import com.campus.repository.ResourceBookingDetailsRepository;
import com.campus.repository.ResourceBookingRepository;
import com.campus.service.ResourceBookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class ResourceBookingController extends ControllerSupport {

    private final ResourceBookingRepository bookingRepository;
    private final ResourceBookingDetailsRepository detailsRepository;
    private final ResourceBookingService bookingService;

    public ResourceBookingController(
            ResourceBookingRepository bookingRepository,
            ResourceBookingDetailsRepository detailsRepository,
            ResourceBookingService bookingService) {
        this.bookingRepository = bookingRepository;
        this.detailsRepository = detailsRepository;
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<ResourceBooking> getBookings() {
        return bookingRepository.findAll();
    }

    @GetMapping("/details")
    public List<ResourceBookingDetails> getBookingDetails() {
        return detailsRepository.findAll();
    }

    @GetMapping("/details/{bookingId}")
    public ResourceBookingDetails getBookingDetails(@PathVariable Long bookingId) {
        return require(detailsRepository, bookingId, "Booking details");
    }

    @GetMapping("/availability")
    public Map<String, Boolean> checkAvailability(
            @RequestParam String resourceType,
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) String buildingName,
            @RequestParam(required = false) Integer floorNumber,
            @RequestParam(required = false) Long equipmentId,
            @RequestParam LocalDate date,
            @RequestParam LocalTime startTime,
            @RequestParam LocalTime endTime) {
        boolean available = bookingService.isAvailable(
                resourceType,
                roomNumber,
                buildingName,
                floorNumber,
                equipmentId,
                date,
                startTime,
                endTime);
        return Map.of("available", available);
    }

    @GetMapping("/{bookingId}")
    public ResourceBooking getBooking(@PathVariable Long bookingId) {
        return require(bookingRepository, bookingId, "Booking");
    }

    @PostMapping
    public ResponseEntity<ResourceBooking> createBooking(@RequestBody ResourceBooking booking) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(booking));
    }

    @PutMapping("/{bookingId}")
    public ResourceBooking replaceBooking(
            @PathVariable Long bookingId,
            @RequestBody ResourceBooking booking) {
        return bookingService.replace(bookingId, booking);
    }

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long bookingId) {
        bookingService.delete(bookingId);
        return ResponseEntity.noContent().build();
    }
}
