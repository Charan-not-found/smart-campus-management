package com.campus.repository;

import com.campus.model.ResourceBookingDetails;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceBookingDetailsRepository
        extends JpaRepository<ResourceBookingDetails, Long> {
}
