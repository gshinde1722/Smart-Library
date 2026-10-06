package com.smartlibrary.service;

import com.smartlibrary.dto.AuthDto;
import com.smartlibrary.entity.College;
import com.smartlibrary.entity.Student;
import com.smartlibrary.entity.User;
import com.smartlibrary.exception.BadRequestException;
import com.smartlibrary.exception.ResourceNotFoundException;
import com.smartlibrary.exception.UnauthorizedCollegeAccessException;
import com.smartlibrary.repository.CollegeRepository;
import com.smartlibrary.repository.StudentRepository;
import com.smartlibrary.repository.UserRepository;
import com.smartlibrary.security.JwtTokenProvider;
import com.smartlibrary.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final CollegeRepository collegeRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       CollegeRepository collegeRepository,
                       StudentRepository studentRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.collegeRepository = collegeRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        String studentBarcode = null;
        if ("ROLE_STUDENT".equals(principal.getRole())) {
            Optional<Student> studentOpt = studentRepository.findByUserId(principal.getId());
            if (studentOpt.isPresent()) {
                studentBarcode = studentOpt.get().getStudentBarcode();
            }
        }

        return new AuthDto.AuthResponse(
                jwt,
                principal.getId(),
                principal.getUsername(),
                principal.getFullName(),
                principal.getRole(),
                principal.getCollegeId(),
                principal.getCollegeName(),
                principal.getCollegeCode(),
                studentBarcode
        );
    }

    @Transactional
    public AuthDto.AuthResponse registerStudent(AuthDto.StudentRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username or Email is already taken");
        }

        College college = collegeRepository.findById(request.getCollegeId())
                .orElseThrow(() -> new ResourceNotFoundException("College not found with id: " + request.getCollegeId()));

        if (!"ACTIVE".equalsIgnoreCase(college.getStatus())) {
            throw new BadRequestException("Selected college is currently inactive");
        }

        if (studentRepository.findByCollegeIdAndStudentIdNumber(college.getId(), request.getStudentIdNumber()).isPresent()) {
            throw new BadRequestException("Student ID Number already registered in this college");
        }

        User user = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                "ROLE_STUDENT",
                college
        );
        User savedUser = userRepository.save(user);

        // Generate unique barcode for student: STU-{COLLEGE_CODE}-{UNIQUE}
        String barcode = "STU-" + college.getCode().toUpperCase() + "-" + (1000 + studentRepository.countByCollegeId(college.getId()) + 1);
        while (studentRepository.findByStudentBarcode(barcode).isPresent()) {
            barcode = "STU-" + college.getCode().toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }

        Student student = new Student(
                savedUser,
                college,
                request.getStudentIdNumber(),
                barcode,
                request.getDepartment(),
                request.getYearOfStudy(),
                request.getPhone()
        );
        studentRepository.save(student);

        // Auto authenticate after registration
        UserPrincipal principal = UserPrincipal.create(savedUser);
        String jwt = tokenProvider.generateToken(principal);

        return new AuthDto.AuthResponse(
                jwt,
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getFullName(),
                savedUser.getRole(),
                college.getId(),
                college.getName(),
                college.getCode(),
                barcode
        );
    }

    public UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
            throw new BadRequestException("No authenticated user found in session");
        }
        return (UserPrincipal) authentication.getPrincipal();
    }

    public void validateCollegeAccess(Long requestedCollegeId) {
        UserPrincipal currentUser = getCurrentUser();
        if ("ROLE_SUPER_ADMIN".equals(currentUser.getRole())) {
            return; // Super Admin can access all colleges
        }
        if (currentUser.getCollegeId() == null || !currentUser.getCollegeId().equals(requestedCollegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college access forbidden. You cannot access data of another college.");
        }
    }
}
