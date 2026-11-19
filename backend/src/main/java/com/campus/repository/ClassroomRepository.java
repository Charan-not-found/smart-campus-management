package com.campus.repository;

import com.campus.model.Classroom;
import com.campus.model.ClassroomId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassroomRepository extends JpaRepository<Classroom, ClassroomId> {
}
