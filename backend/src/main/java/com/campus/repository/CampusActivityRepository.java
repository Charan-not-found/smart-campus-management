package com.campus.repository;

import com.campus.model.CampusActivity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampusActivityRepository extends JpaRepository<CampusActivity, Long> {
}
