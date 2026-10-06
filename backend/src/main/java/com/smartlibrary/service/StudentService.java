package com.smartlibrary.service;

import com.smartlibrary.dto.StudentDto;
import com.smartlibrary.entity.Student;
import com.smartlibrary.entity.User;
import com.smartlibrary.exception.ResourceNotFoundException;
import com.smartlibrary.exception.UnauthorizedCollegeAccessException;
import com.smartlibrary.repository.LoanRepository;
import com.smartlibrary.repository.StudentRepository;
import com.smartlibrary.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;

    public StudentService(StudentRepository studentRepository,
                          UserRepository userRepository,
                          LoanRepository loanRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
    }

    public StudentDto.StudentResponse getStudentProfile(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + userId));
        return mapToResponse(student);
    }

    public Student getStudentEntityByUserId(Long userId) {
        return studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + userId));
    }

    @Transactional
    public StudentDto.StudentResponse updateStudentProfile(Long userId, StudentDto.StudentUpdateRequest request) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + userId));

        User user = student.getUser();
        user.setFullName(request.getFullName());
        userRepository.save(user);

        student.setDepartment(request.getDepartment());
        student.setYearOfStudy(request.getYearOfStudy());
        student.setPhone(request.getPhone());

        return mapToResponse(studentRepository.save(student));
    }

    public List<StudentDto.StudentResponse> getStudentsByCollege(Long collegeId) {
        return studentRepository.findByCollegeId(collegeId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<StudentDto.StudentResponse> searchStudentsInCollege(Long collegeId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getStudentsByCollege(collegeId);
        }
        return studentRepository.searchStudents(collegeId, keyword).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public StudentDto.StudentResponse getStudentByBarcode(String barcode, Long collegeId) {
        Student student = studentRepository.findByCollegeIdAndStudentBarcode(collegeId, barcode)
                .orElseGet(() -> studentRepository.findByCollegeIdAndStudentIdNumber(collegeId, barcode)
                        .orElseThrow(() -> new ResourceNotFoundException("No student found with barcode or ID: " + barcode)));

        if (!student.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college error: Student belongs to another college.");
        }

        return mapToResponse(student);
    }

    @Transactional
    public void toggleStudentStatus(Long studentId, Long collegeId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        if (!student.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college error: Student belongs to another college.");
        }

        User user = student.getUser();
        user.setActive(!user.isActive());
        userRepository.save(user);
    }

    private StudentDto.StudentResponse mapToResponse(Student student) {
        StudentDto.StudentResponse dto = new StudentDto.StudentResponse();
        dto.setId(student.getId());
        dto.setUserId(student.getUser().getId());
        dto.setUsername(student.getUser().getUsername());
        dto.setFullName(student.getUser().getFullName());
        dto.setCollegeId(student.getCollege().getId());
        dto.setCollegeName(student.getCollege().getName());
        dto.setCollegeCode(student.getCollege().getCode());
        dto.setStudentIdNumber(student.getStudentIdNumber());
        dto.setStudentBarcode(student.getStudentBarcode());
        dto.setDepartment(student.getDepartment());
        dto.setYearOfStudy(student.getYearOfStudy());
        dto.setPhone(student.getPhone());
        dto.setMaxBooksAllowed(student.getMaxBooksAllowed());
        dto.setActiveLoansCount(loanRepository.countByStudentIdAndStatus(student.getId(), "ACTIVE"));
        return dto;
    }
}
