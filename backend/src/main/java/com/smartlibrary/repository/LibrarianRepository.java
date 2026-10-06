package com.smartlibrary.repository;

import com.smartlibrary.entity.Librarian;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LibrarianRepository extends JpaRepository<Librarian, Long> {
    Optional<Librarian> findByUserId(Long userId);
    List<Librarian> findByCollegeId(Long collegeId);
    long countByCollegeId(Long collegeId);
}
