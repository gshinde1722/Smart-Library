package com.smartlibrary.repository;

import com.smartlibrary.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByCollegeIdAndStudentBarcode(Long collegeId, String studentBarcode);
    Optional<Student> findByStudentBarcode(String studentBarcode);
    Optional<Student> findByCollegeIdAndStudentIdNumber(Long collegeId, String studentIdNumber);
    List<Student> findByCollegeId(Long collegeId);
    long countByCollegeId(Long collegeId);

    @Query("SELECT s FROM Student s WHERE s.college.id = :collegeId AND " +
           "(LOWER(s.studentIdNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.studentBarcode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.department) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Student> searchStudents(@Param("collegeId") Long collegeId, @Param("keyword") String keyword);
}
