package com.smartlibrary.service;

import com.smartlibrary.dto.LibrarianDto;
import com.smartlibrary.entity.College;
import com.smartlibrary.entity.Librarian;
import com.smartlibrary.entity.User;
import com.smartlibrary.exception.BadRequestException;
import com.smartlibrary.exception.ResourceNotFoundException;
import com.smartlibrary.exception.UnauthorizedCollegeAccessException;
import com.smartlibrary.repository.CollegeRepository;
import com.smartlibrary.repository.LibrarianRepository;
import com.smartlibrary.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LibrarianService {

    private final LibrarianRepository librarianRepository;
    private final UserRepository userRepository;
    private final CollegeRepository collegeRepository;
    private final PasswordEncoder passwordEncoder;

    public LibrarianService(LibrarianRepository librarianRepository,
                            UserRepository userRepository,
                            CollegeRepository collegeRepository,
                            PasswordEncoder passwordEncoder) {
        this.librarianRepository = librarianRepository;
        this.userRepository = userRepository;
        this.collegeRepository = collegeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LibrarianDto.LibrarianResponse createLibrarian(LibrarianDto.LibrarianCreateRequest request, Long collegeId) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username or Email is already taken");
        }

        College college = collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException("College not found with id: " + collegeId));

        User user = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                "ROLE_LIBRARIAN",
                college
        );
        User savedUser = userRepository.save(user);

        Librarian librarian = new Librarian(
                savedUser,
                college,
                request.getEmployeeId(),
                request.getPhone()
        );
        Librarian savedLibrarian = librarianRepository.save(librarian);

        return mapToResponse(savedLibrarian);
    }

    public List<LibrarianDto.LibrarianResponse> getLibrariansByCollege(Long collegeId) {
        return librarianRepository.findByCollegeId(collegeId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteLibrarian(Long librarianId, Long collegeId) {
        Librarian librarian = librarianRepository.findById(librarianId)
                .orElseThrow(() -> new ResourceNotFoundException("Librarian not found with id: " + librarianId));

        if (!librarian.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college error: Librarian belongs to another college.");
        }

        librarianRepository.delete(librarian);
        userRepository.delete(librarian.getUser());
    }

    private LibrarianDto.LibrarianResponse mapToResponse(Librarian librarian) {
        LibrarianDto.LibrarianResponse dto = new LibrarianDto.LibrarianResponse();
        dto.setId(librarian.getId());
        dto.setUserId(librarian.getUser().getId());
        dto.setUsername(librarian.getUser().getUsername());
        dto.setFullName(librarian.getUser().getFullName());
        dto.setEmployeeId(librarian.getEmployeeId());
        dto.setPhone(librarian.getPhone());
        dto.setCollegeId(librarian.getCollege().getId());
        dto.setCollegeName(librarian.getCollege().getName());
        return dto;
    }
}
