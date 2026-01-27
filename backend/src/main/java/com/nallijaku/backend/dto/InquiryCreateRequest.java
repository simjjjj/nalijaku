package com.nallijaku.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 교육 도입 문의 생성 요청 DTO
 */
public class InquiryCreateRequest {
    
    @NotBlank(message = "기관명은 필수입니다")
    private String organizationName;
    
    @NotBlank(message = "담당자명은 필수입니다")
    private String contactPerson;
    
    @NotBlank(message = "연락처는 필수입니다")
    private String phone;
    
    @Email(message = "올바른 이메일 형식이 아닙니다")
    private String email;
    
    private String studentCount;
    private String preferredDate;
    private String message;
    
    @NotEmpty(message = "최소 1개 이상의 강좌를 선택해야 합니다")
    private List<Long> courseIds;
    
    // Getters and Setters
    public String getOrganizationName() {
        return organizationName;
    }
    
    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }
    
    public String getContactPerson() {
        return contactPerson;
    }
    
    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getStudentCount() {
        return studentCount;
    }
    
    public void setStudentCount(String studentCount) {
        this.studentCount = studentCount;
    }
    
    public String getPreferredDate() {
        return preferredDate;
    }
    
    public void setPreferredDate(String preferredDate) {
        this.preferredDate = preferredDate;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public List<Long> getCourseIds() {
        return courseIds;
    }
    
    public void setCourseIds(List<Long> courseIds) {
        this.courseIds = courseIds;
    }
}
