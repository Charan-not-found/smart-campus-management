package com.campus.controller;

import com.campus.exception.NotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

public abstract class ControllerSupport {

    protected <T, ID> T require(
            JpaRepository<T, ID> repository,
            ID id,
            String resourceName) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(resourceName + " not found."));
    }

    protected <T, ID> void requireExists(
            JpaRepository<T, ID> repository,
            ID id,
            String resourceName) {
        if (!repository.existsById(id)) {
            throw new NotFoundException(resourceName + " not found.");
        }
    }
}
