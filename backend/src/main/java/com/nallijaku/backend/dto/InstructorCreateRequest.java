package com.nallijaku.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 강사 등록 요청 DTO
 */
public class InstructorCreateRequest {
    
    @NotBlank(message = "강사명은 필수입니다")
    @Size(max = 50, message = "강사명은 50자 이하여야 합니다")
    private String name;
    
    @NotBlank(message = "지역은 필수입니다")
    @Size(max = 20, message = "지역은 20자 이하여야 합니다")
    private String region;
    
    @NotBlank(message = "부제목은 필수입니다")
    @Size(max = 200, message = "부제목은 200자 이하여야 합니다")
    private String subtitle;
    
    private String profileDescription;
    private String curriculum;
    private String education;      // JSON 문자열
    private String certificates;   // JSON 문자열
    private String experience;     // JSON 문자열
    private String awards;         // JSON 문자열
    private Boolean isFeatured = false;
    private Long userId;           // 연결할 사용자 ID
    
    // 기본 생성자
    public InstructorCreateRequest() {}
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getRegion() {
        return region;
    }
    
    public void setRegion(String region) {
        this.region = region;
    }
    
    public String getSubtitle() {
        return subtitle;
    }
    
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }
    
    public String getProfileDescription() {
        return profileDescription;
    }
    
    public void setProfileDescription(String profileDescription) {
        this.profileDescription = profileDescription;
    }
    
    public String getCurriculum() {
        return curriculum;
    }
    
    public void setCurriculum(String curriculum) {
        this.curriculum = curriculum;
    }
    
    public String getEducation() {
        return education;
    }
    
    public void setEducation(String education) {
        this.education = education;
    }
    
    public String getCertificates() {
        return certificates;
    }
    
    public void setCertificates(String certificates) {
        this.certificates = certificates;
    }
    
    public String getExperience() {
        return experience;
    }
    
    public void setExperience(String experience) {
        this.experience = experience;
    }
    
    public String getAwards() {
        return awards;
    }
    
    public void setAwards(String awards) {
        this.awards = awards;
    }
    
    public Boolean getIsFeatured() {
        return isFeatured;
    }
    
    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
