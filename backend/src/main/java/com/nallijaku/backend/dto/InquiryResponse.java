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
    private List<CourseDetailInfo> courseDetails;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static class CourseInfo {
        private Long id;
        private String title;
        private String category;
        private Integer price;
        private List<LearningMaterialInfo> learningMaterials;
        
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
        public Integer getPrice() { return price; }
        public void setPrice(Integer price) { this.price = price; }
        public List<LearningMaterialInfo> getLearningMaterials() { return learningMaterials; }
        public void setLearningMaterials(List<LearningMaterialInfo> learningMaterials) { 
            this.learningMaterials = learningMaterials; 
        }
    }
    
    public static class LearningMaterialInfo {
        private Long id;
        private String title;
        private Integer price;
        private String duration;
        
        public LearningMaterialInfo(Long id, String title, Integer price, String duration) {
            this.id = id;
            this.title = title;
            this.price = price;
            this.duration = duration;
        }
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getPrice() { return price; }
        public void setPrice(Integer price) { this.price = price; }
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
    }
    
    public static class CourseDetailInfo {
        private Long courseId;
        private List<Long> selectedModules;
        private String droneOption;
        private Integer droneQuantity;
        
        public CourseDetailInfo(Long courseId, List<Long> selectedModules, String droneOption, Integer droneQuantity) {
            this.courseId = courseId;
            this.selectedModules = selectedModules;
            this.droneOption = droneOption;
            this.droneQuantity = droneQuantity;
        }
        
        public Long getCourseId() { return courseId; }
        public void setCourseId(Long courseId) { this.courseId = courseId; }
        public List<Long> getSelectedModules() { return selectedModules; }
        public void setSelectedModules(List<Long> selectedModules) { this.selectedModules = selectedModules; }
        public String getDroneOption() { return droneOption; }
        public void setDroneOption(String droneOption) { this.droneOption = droneOption; }
        public Integer getDroneQuantity() { return droneQuantity; }
        public void setDroneQuantity(Integer droneQuantity) { this.droneQuantity = droneQuantity; }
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
        
        // courses 정보 (learningMaterials 포함)
        response.setCourses(
            inquiry.getInquiryCourses().stream()
                .map(ic -> {
                    CourseInfo courseInfo = new CourseInfo(
                        ic.getCourse().getId(),
                        ic.getCourse().getTitle(),
                        ic.getCourse().getCategory()
                    );
                    
                    // 코스의 learningMaterials 추가
                    if (ic.getCourse().getLearningMaterials() != null) {
                        List<LearningMaterialInfo> materials = ic.getCourse().getLearningMaterials().stream()
                            .map(lm -> new LearningMaterialInfo(
                                lm.getId(),
                                lm.getTitle(),
                                lm.getPrice(),
                                lm.getDuration()
                            ))
                            .collect(Collectors.toList());
                        courseInfo.setLearningMaterials(materials);
                    }
                    
                    return courseInfo;
                })
                .collect(Collectors.toList())
        );
        
        // courseDetails 정보 (선택된 모듈과 드론 옵션)
        response.setCourseDetails(
            inquiry.getInquiryCourses().stream()
                .map(ic -> {
                    List<Long> selectedModules = null;
                    
                    // JSON 문자열을 List<Long>으로 변환
                    if (ic.getSelectedModules() != null && !ic.getSelectedModules().isEmpty()) {
                        try {
                            com.fasterxml.jackson.databind.ObjectMapper mapper = 
                                new com.fasterxml.jackson.databind.ObjectMapper();
                            selectedModules = mapper.readValue(
                                ic.getSelectedModules(), 
                                new com.fasterxml.jackson.core.type.TypeReference<List<Long>>() {}
                            );
                        } catch (Exception e) {
                            // JSON 파싱 실패 시 빈 리스트
                            selectedModules = new java.util.ArrayList<>();
                        }
                    }
                    
                    return new CourseDetailInfo(
                        ic.getCourse().getId(),
                        selectedModules,
                        ic.getDroneOption() != null ? ic.getDroneOption() : "none",
                        ic.getDroneQuantity() != null ? ic.getDroneQuantity() : 0
                    );
                })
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
    
    public List<CourseDetailInfo> getCourseDetails() { return courseDetails; }
    public void setCourseDetails(List<CourseDetailInfo> courseDetails) { this.courseDetails = courseDetails; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
