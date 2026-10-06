package com.smartlibrary.repository;

import com.smartlibrary.entity.CollegeRegistrationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollegeRegistrationRequestRepository extends JpaRepository<CollegeRegistrationRequest, Long> {
    List<CollegeRegistrationRequest> findByOrderByRequestedAtDesc();
    List<CollegeRegistrationRequest> findByStatusOrderByRequestedAtDesc(String status);
}
