package com.smartlibrary.controller;

import com.smartlibrary.dto.ApiResponse;
import com.smartlibrary.dto.CollegeDto;
import com.smartlibrary.entity.CollegeRegistrationRequest;
import com.smartlibrary.service.CollegeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CollegeRegistrationController {

    private final CollegeService collegeService;

    public CollegeRegistrationController(CollegeService collegeService) {
        this.collegeService = collegeService;
    }

    @GetMapping("/colleges/public")
    public ResponseEntity<ApiResponse<List<CollegeDto.CollegeResponse>>> getPublicColleges() {
        List<CollegeDto.CollegeResponse> colleges = collegeService.getPublicActiveColleges();
        return ResponseEntity.ok(ApiResponse.ok("Active colleges retrieved", colleges));
    }

    @PostMapping("/college-registration")
    public ResponseEntity<ApiResponse<CollegeRegistrationRequest>> submitRequest(
            @Valid @RequestBody CollegeDto.CollegeRegistrationRequestDto requestDto) {
        CollegeRegistrationRequest savedRequest = collegeService.submitRegistrationRequest(requestDto);
        return ResponseEntity.ok(ApiResponse.ok(
                "Your college registration request has been submitted successfully and is pending review by the platform Super Admin.",
                savedRequest));
    }
}
