package com.nallijaku.backend.dto;

import com.nallijaku.backend.entity.Inquiry;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 교육 도입 문의 응답 DTO
 */
public class InquiryResponse {
    
    private Long id;
    private Long userId;
    private String username;
    private String organizationName;
    private String contactPerson;
    private String phone;
    private String email;
    private String studentCount;
    private String preferredDate;
    private String message;
    private String status;
    private List<CourseInfo> courses;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static class CourseInfo {
        private Long id;
        private String title;
        private String category;
        
        public CourseInfo(Long id, String title, String category) {
            this.id = id;
            this.title = title;
            this.category = category;
        }
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
    }
    
    public static InquiryResponse fromEntity(Inquiry inquiry) {
        InquiryResponse response = new InquiryResponse();
        response.setId(inquiry.getId());
        response.setUserId(inquiry.getUser().getId());
        response.setUsername(inquiry.getUser().getUsername());
        response.setOrganizationName(inquiry.getOrganizationName());
        response.setContactPerson(inquiry.getContactPerson());
        response.setPhone(inquiry.getPhone());
        response.setEmail(inquiry.getEmail());
        response.setStudentCount(inquiry.getStudentCount());
        response.setPreferredDate(inquiry.getPreferredDate());
        response.setMessage(inquiry.getMessage());
        response.setStatus(inquiry.getStatus().name());
        response.setCourses(
            inquiry.getInquiryCourses().stream()
                .map(ic -> new CourseInfo(
                    ic.getCourse().getId(),
                    ic.getCourse().getTitle(),
                    ic.getCourse().getCategory()
                ))
                .collect(Collectors.toList())
        );
        response.setCreatedAt(inquiry.getCreatedAt());
        response.setUpdatedAt(inquiry.getUpdatedAt());
        return response;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
    
    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getStudentCount() { return studentCount; }
    public void setStudentCount(String studentCount) { this.studentCount = studentCount; }
    
    public String getPreferredDate() { return preferredDate; }
    public void setPreferredDate(String preferredDate) { this.preferredDate = preferredDate; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public List<CourseInfo> getCourses() { return courses; }
    public void setCourses(List<CourseInfo> courses) { this.courses = courses; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
