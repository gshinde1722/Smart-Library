package com.smartlibrary.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class CollegeDto {

    public static class CollegeRegistrationRequestDto {
        @NotBlank(message = "College name is required")
        private String collegeName;

        @NotBlank(message = "Official email is required")
        @Email(message = "Invalid email format")
        private String officialEmail;

        private String collegeWebsite;

        @NotBlank(message = "Requester name is required")
        private String requesterName;

        @NotBlank(message = "Requester role is required")
        private String requesterRole;

        @NotBlank(message = "Contact number is required")
        private String contactNumber;

        public String getCollegeName() {
            return collegeName;
        }

        public void setCollegeName(String collegeName) {
            this.collegeName = collegeName;
        }

        public String getOfficialEmail() {
            return officialEmail;
        }

        public void setOfficialEmail(String officialEmail) {
            this.officialEmail = officialEmail;
        }

        public String getCollegeWebsite() {
            return collegeWebsite;
        }

        public void setCollegeWebsite(String collegeWebsite) {
            this.collegeWebsite = collegeWebsite;
        }

        public String getRequesterName() {
            return requesterName;
        }

        public void setRequesterName(String requesterName) {
            this.requesterName = requesterName;
        }

        public String getRequesterRole() {
            return requesterRole;
        }

        public void setRequesterRole(String requesterRole) {
            this.requesterRole = requesterRole;
        }

        public String getContactNumber() {
            return contactNumber;
        }

        public void setContactNumber(String contactNumber) {
            this.contactNumber = contactNumber;
        }
    }

    public static class ReviewRegistrationRequest {
        @NotBlank(message = "Status must be APPROVED or REJECTED")
        private String status; // APPROVED, REJECTED

        private String collegeCode; // Used when approving
        private String adminUsername; // Used when approving
        private String adminPassword; // Used when approving

        private String rejectionReason;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getCollegeCode() {
            return collegeCode;
        }

        public void setCollegeCode(String collegeCode) {
            this.collegeCode = collegeCode;
        }

        public String getAdminUsername() {
            return adminUsername;
        }

        public void setAdminUsername(String adminUsername) {
            this.adminUsername = adminUsername;
        }

        public String getAdminPassword() {
            return adminPassword;
        }

        public void setAdminPassword(String adminPassword) {
            this.adminPassword = adminPassword;
        }

        public String getRejectionReason() {
            return rejectionReason;
        }

        public void setRejectionReason(String rejectionReason) {
            this.rejectionReason = rejectionReason;
        }
    }

    public static class CollegeResponse {
        private Long id;
        private String name;
        private String code;
        private String officialEmail;
        private String website;
        private String contactNumber;
        private String status;
        private LocalDateTime createdAt;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getOfficialEmail() {
            return officialEmail;
        }

        public void setOfficialEmail(String officialEmail) {
            this.officialEmail = officialEmail;
        }

        public String getWebsite() {
            return website;
        }

        public void setWebsite(String website) {
            this.website = website;
        }

        public String getContactNumber() {
            return contactNumber;
        }

        public void setContactNumber(String contactNumber) {
            this.contactNumber = contactNumber;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }
    }
}
