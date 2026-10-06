package com.smartlibrary.controller;

import com.smartlibrary.dto.ApiResponse;
import com.smartlibrary.dto.CollegeDto;
import com.smartlibrary.dto.DashboardStatsDto;
import com.smartlibrary.entity.CollegeRegistrationRequest;
import com.smartlibrary.service.CollegeService;
import com.smartlibrary.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminController {

    private final CollegeService collegeService;
    private final DashboardService dashboardService;

    public SuperAdminController(CollegeService collegeService, DashboardService dashboardService) {
        this.collegeService = collegeService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDto.SuperAdminDashboardDto>> getDashboard() {
        DashboardStatsDto.SuperAdminDashboardDto stats = dashboardService.getSuperAdminDashboard();
        return ResponseEntity.ok(ApiResponse.ok("Super Admin dashboard stats retrieved", stats));
    }

    @GetMapping("/colleges")
    public ResponseEntity<ApiResponse<List<CollegeDto.CollegeResponse>>> getAllColleges() {
        List<CollegeDto.CollegeResponse> colleges = collegeService.getAllColleges();
        return ResponseEntity.ok(ApiResponse.ok("All colleges retrieved", colleges));
    }

    @PatchMapping("/colleges/{id}/toggle-status")
    public ResponseEntity<ApiResponse<CollegeDto.CollegeResponse>> toggleCollegeStatus(@PathVariable Long id) {
        CollegeDto.CollegeResponse updated = collegeService.toggleCollegeStatus(id);
        return ResponseEntity.ok(ApiResponse.ok("College status updated to " + updated.getStatus(), updated));
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse<List<CollegeRegistrationRequest>>> getRequests(
            @RequestParam(required = false) String status) {
        List<CollegeRegistrationRequest> requests;
        if ("PENDING".equalsIgnoreCase(status)) {
            requests = collegeService.getPendingRegistrationRequests();
        } else {
            requests = collegeService.getAllRegistrationRequests();
        }
        return ResponseEntity.ok(ApiResponse.ok("Registration requests retrieved", requests));
    }

    @PostMapping("/requests/{id}/review")
    public ResponseEntity<ApiResponse<CollegeRegistrationRequest>> reviewRequest(
            @PathVariable Long id,
            @Valid @RequestBody CollegeDto.ReviewRegistrationRequest reviewDto) {
        CollegeRegistrationRequest reviewed = collegeService.reviewRegistrationRequest(id, reviewDto);
        return ResponseEntity.ok(ApiResponse.ok("Registration request has been " + reviewed.getStatus().toLowerCase(), reviewed));
    }
}
