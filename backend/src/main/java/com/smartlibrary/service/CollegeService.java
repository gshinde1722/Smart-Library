package com.smartlibrary.service;

import com.smartlibrary.dto.CollegeDto;
import com.smartlibrary.entity.College;
import com.smartlibrary.entity.CollegeAdmin;
import com.smartlibrary.entity.CollegeRegistrationRequest;
import com.smartlibrary.entity.User;
import com.smartlibrary.exception.BadRequestException;
import com.smartlibrary.exception.ResourceNotFoundException;
import com.smartlibrary.repository.CollegeAdminRepository;
import com.smartlibrary.repository.CollegeRegistrationRequestRepository;
import com.smartlibrary.repository.CollegeRepository;
import com.smartlibrary.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CollegeService {

    private final CollegeRepository collegeRepository;
    private final CollegeRegistrationRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final CollegeAdminRepository collegeAdminRepository;
    private final PasswordEncoder passwordEncoder;

    public CollegeService(CollegeRepository collegeRepository,
                          CollegeRegistrationRequestRepository requestRepository,
                          UserRepository userRepository,
                          CollegeAdminRepository collegeAdminRepository,
                          PasswordEncoder passwordEncoder) {
        this.collegeRepository = collegeRepository;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.collegeAdminRepository = collegeAdminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<CollegeDto.CollegeResponse> getPublicActiveColleges() {
        return collegeRepository.findAll().stream()
                .filter(c -> "ACTIVE".equalsIgnoreCase(c.getStatus()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<CollegeDto.CollegeResponse> getAllColleges() {
        return collegeRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CollegeDto.CollegeResponse getCollegeById(Long id) {
        College college = collegeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("College not found with id: " + id));
        return mapToResponse(college);
    }

    @Transactional
    public CollegeDto.CollegeResponse toggleCollegeStatus(Long id) {
        College college = collegeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("College not found with id: " + id));
        if ("ACTIVE".equalsIgnoreCase(college.getStatus())) {
            college.setStatus("INACTIVE");
        } else {
            college.setStatus("ACTIVE");
        }
        return mapToResponse(collegeRepository.save(college));
    }

    @Transactional
    public CollegeRegistrationRequest submitRegistrationRequest(CollegeDto.CollegeRegistrationRequestDto dto) {
        CollegeRegistrationRequest req = new CollegeRegistrationRequest();
        req.setCollegeName(dto.getCollegeName());
        req.setOfficialEmail(dto.getOfficialEmail());
        req.setCollegeWebsite(dto.getCollegeWebsite());
        req.setRequesterName(dto.getRequesterName());
        req.setRequesterRole(dto.getRequesterRole());
        req.setContactNumber(dto.getContactNumber());
        req.setStatus("PENDING");
        return requestRepository.save(req);
    }

    public List<CollegeRegistrationRequest> getAllRegistrationRequests() {
        return requestRepository.findByOrderByRequestedAtDesc();
    }

    public List<CollegeRegistrationRequest> getPendingRegistrationRequests() {
        return requestRepository.findByStatusOrderByRequestedAtDesc("PENDING");
    }

    @Transactional
    public CollegeRegistrationRequest reviewRegistrationRequest(Long requestId, CollegeDto.ReviewRegistrationRequest reviewDto) {
        CollegeRegistrationRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration request not found with id: " + requestId));

        if (!"PENDING".equalsIgnoreCase(req.getStatus())) {
            throw new BadRequestException("Request has already been processed with status: " + req.getStatus());
        }

        if ("APPROVED".equalsIgnoreCase(reviewDto.getStatus())) {
            String code = reviewDto.getCollegeCode();
            if (code == null || code.trim().isEmpty()) {
                code = req.getCollegeName().replaceAll("[^a-zA-Z]", "").toUpperCase();
                if (code.length() > 6) {
                    code = code.substring(0, 6);
                }
                if (code.isEmpty()) {
                    code = "COL" + (System.currentTimeMillis() % 10000);
                }
            }
            code = code.toUpperCase();

            // Ensure unique code
            if (collegeRepository.existsByCode(code)) {
                code = code + (int)(Math.random() * 100);
            }

            // Create College
            College college = new College(
                    req.getCollegeName(),
                    code,
                    req.getOfficialEmail(),
                    req.getCollegeWebsite(),
                    req.getContactNumber()
            );
            College savedCollege = collegeRepository.save(college);

            // Create default College Admin User
            String adminUsername = reviewDto.getAdminUsername();
            if (adminUsername == null || adminUsername.trim().isEmpty()) {
                adminUsername = "admin." + code.toLowerCase() + "@smartlib.edu";
            }

            String adminPassword = reviewDto.getAdminPassword();
            if (adminPassword == null || adminPassword.trim().isEmpty()) {
                adminPassword = "Admin@" + code;
            }

            if (!userRepository.existsByUsername(adminUsername)) {
                User adminUser = new User(
                        adminUsername,
                        passwordEncoder.encode(adminPassword),
                        req.getRequesterName() + " (Admin)",
                        "ROLE_COLLEGE_ADMIN",
                        savedCollege
                );
                User savedUser = userRepository.save(adminUser);

                CollegeAdmin collegeAdmin = new CollegeAdmin(
                        savedUser,
                        savedCollege,
                        req.getRequesterRole(),
                        req.getContactNumber()
                );
                collegeAdminRepository.save(collegeAdmin);
            }

            req.setStatus("APPROVED");
            req.setReviewedAt(LocalDateTime.now());
        } else if ("REJECTED".equalsIgnoreCase(reviewDto.getStatus())) {
            req.setStatus("REJECTED");
            req.setRejectionReason(reviewDto.getRejectionReason());
            req.setReviewedAt(LocalDateTime.now());
        } else {
            throw new BadRequestException("Invalid status: " + reviewDto.getStatus());
        }

        return requestRepository.save(req);
    }

    private CollegeDto.CollegeResponse mapToResponse(College college) {
        CollegeDto.CollegeResponse dto = new CollegeDto.CollegeResponse();
        dto.setId(college.getId());
        dto.setName(college.getName());
        dto.setCode(college.getCode());
        dto.setOfficialEmail(college.getOfficialEmail());
        dto.setWebsite(college.getWebsite());
        dto.setContactNumber(college.getContactNumber());
        dto.setStatus(college.getStatus());
        dto.setCreatedAt(college.getCreatedAt());
        return dto;
    }
}
