package com.smartlibrary.dto;

public class DashboardStatsDto {

    public static class StudentDashboardDto {
        private long totalBorrowed;
        private long currentlyIssued;
        private long overdueBooks;
        private int maxBooksAllowed;
        private String studentBarcode;

        public long getTotalBorrowed() {
            return totalBorrowed;
        }

        public void setTotalBorrowed(long totalBorrowed) {
            this.totalBorrowed = totalBorrowed;
        }

        public long getCurrentlyIssued() {
            return currentlyIssued;
        }

        public void setCurrentlyIssued(long currentlyIssued) {
            this.currentlyIssued = currentlyIssued;
        }

        public long getOverdueBooks() {
            return overdueBooks;
        }

        public void setOverdueBooks(long overdueBooks) {
            this.overdueBooks = overdueBooks;
        }

        public int getMaxBooksAllowed() {
            return maxBooksAllowed;
        }

        public void setMaxBooksAllowed(int maxBooksAllowed) {
            this.maxBooksAllowed = maxBooksAllowed;
        }

        public String getStudentBarcode() {
            return studentBarcode;
        }

        public void setStudentBarcode(String studentBarcode) {
            this.studentBarcode = studentBarcode;
        }
    }

    public static class LibrarianDashboardDto {
        private long totalBooks;
        private long totalCopies;
        private long availableCopies;
        private long issuedCopies;
        private long activeLoans;
        private long overdueLoans;
        private long totalStudents;

        public long getTotalBooks() {
            return totalBooks;
        }

        public void setTotalBooks(long totalBooks) {
            this.totalBooks = totalBooks;
        }

        public long getTotalCopies() {
            return totalCopies;
        }

        public void setTotalCopies(long totalCopies) {
            this.totalCopies = totalCopies;
        }

        public long getAvailableCopies() {
            return availableCopies;
        }

        public void setAvailableCopies(long availableCopies) {
            this.availableCopies = availableCopies;
        }

        public long getIssuedCopies() {
            return issuedCopies;
        }

        public void setIssuedCopies(long issuedCopies) {
            this.issuedCopies = issuedCopies;
        }

        public long getActiveLoans() {
            return activeLoans;
        }

        public void setActiveLoans(long activeLoans) {
            this.activeLoans = activeLoans;
        }

        public long getOverdueLoans() {
            return overdueLoans;
        }

        public void setOverdueLoans(long overdueLoans) {
            this.overdueLoans = overdueLoans;
        }

        public long getTotalStudents() {
            return totalStudents;
        }

        public void setTotalStudents(long totalStudents) {
            this.totalStudents = totalStudents;
        }
    }

    public static class CollegeAdminDashboardDto {
        private long totalStudents;
        private long totalLibrarians;
        private long totalBooks;
        private long totalCopies;
        private long availableCopies;
        private long issuedCopies;
        private long overdueLoans;
        private long totalLoansHistory;

        public long getTotalStudents() {
            return totalStudents;
        }

        public void setTotalStudents(long totalStudents) {
            this.totalStudents = totalStudents;
        }

        public long getTotalLibrarians() {
            return totalLibrarians;
        }

        public void setTotalLibrarians(long totalLibrarians) {
            this.totalLibrarians = totalLibrarians;
        }

        public long getTotalBooks() {
            return totalBooks;
        }

        public void setTotalBooks(long totalBooks) {
            this.totalBooks = totalBooks;
        }

        public long getTotalCopies() {
            return totalCopies;
        }

        public void setTotalCopies(long totalCopies) {
            this.totalCopies = totalCopies;
        }

        public long getAvailableCopies() {
            return availableCopies;
        }

        public void setAvailableCopies(long availableCopies) {
            this.availableCopies = availableCopies;
        }

        public long getIssuedCopies() {
            return issuedCopies;
        }

        public void setIssuedCopies(long issuedCopies) {
            this.issuedCopies = issuedCopies;
        }

        public long getOverdueLoans() {
            return overdueLoans;
        }

        public void setOverdueLoans(long overdueLoans) {
            this.overdueLoans = overdueLoans;
        }

        public long getTotalLoansHistory() {
            return totalLoansHistory;
        }

        public void setTotalLoansHistory(long totalLoansHistory) {
            this.totalLoansHistory = totalLoansHistory;
        }
    }

    public static class SuperAdminDashboardDto {
        private long totalColleges;
        private long activeColleges;
        private long pendingRequests;
        private long approvedRequests;
        private long rejectedRequests;
        private long totalUsers;

        public long getTotalColleges() {
            return totalColleges;
        }

        public void setTotalColleges(long totalColleges) {
            this.totalColleges = totalColleges;
        }

        public long getActiveColleges() {
            return activeColleges;
        }

        public void setActiveColleges(long activeColleges) {
            this.activeColleges = activeColleges;
        }

        public long getPendingRequests() {
            return pendingRequests;
        }

        public void setPendingRequests(long pendingRequests) {
            this.pendingRequests = pendingRequests;
        }

        public long getApprovedRequests() {
            return approvedRequests;
        }

        public void setApprovedRequests(long approvedRequests) {
            this.approvedRequests = approvedRequests;
        }

        public long getRejectedRequests() {
            return rejectedRequests;
        }

        public void setRejectedRequests(long rejectedRequests) {
            this.rejectedRequests = rejectedRequests;
        }

        public long getTotalUsers() {
            return totalUsers;
        }

        public void setTotalUsers(long totalUsers) {
            this.totalUsers = totalUsers;
        }
    }
}
