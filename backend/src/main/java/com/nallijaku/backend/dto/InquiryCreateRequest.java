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
    
    private List<CourseDetail> courseDetails;
    
    /**
     * 코스별 세부 선택사항
     */
    public static class CourseDetail {
        private Long courseId;
        private List<Long> selectedModules;
        private String droneOption = "none"; // none, purchase, rental
        private Integer droneQuantity = 0; // 드론 교구 개수
        
        public Long getCourseId() { return courseId; }
        public void setCourseId(Long courseId) { this.courseId = courseId; }
        
        public List<Long> getSelectedModules() { return selectedModules; }
        public void setSelectedModules(List<Long> selectedModules) { this.selectedModules = selectedModules; }
        
        public String getDroneOption() { return droneOption; }
        public void setDroneOption(String droneOption) { this.droneOption = droneOption; }
        
        public Integer getDroneQuantity() { return droneQuantity; }
        public void setDroneQuantity(Integer droneQuantity) { this.droneQuantity = droneQuantity; }
    }
    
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
        // 하이픈 제거 후 저장
        this.phone = phone != null ? phone.replaceAll("-", "") : null;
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
    
    public List<CourseDetail> getCourseDetails() {
        return courseDetails;
    }
    
    public void setCourseDetails(List<CourseDetail> courseDetails) {
        this.courseDetails = courseDetails;
    }
}
