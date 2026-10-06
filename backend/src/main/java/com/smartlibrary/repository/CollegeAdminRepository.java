package com.smartlibrary.repository;

import com.smartlibrary.entity.CollegeAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CollegeAdminRepository extends JpaRepository<CollegeAdmin, Long> {
    Optional<CollegeAdmin> findByUserId(Long userId);
    Optional<CollegeAdmin> findByCollegeId(Long collegeId);
}
