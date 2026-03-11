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
    
    @Size(max = 50, message = "카테고리는 50자 이하여야 합니다")
    private String category;
    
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
    private Integer hourlyRate = 0; // 시간당 강의료
    
    @Size(max = 50, message = "은행명은 50자 이하여야 합니다")
    private String bankName;        // 은행명
    
    @Size(max = 50, message = "계좌번호는 50자 이하여야 합니다")
    private String accountNumber;   // 계좌번호
    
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
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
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
    
    public Integer getHourlyRate() {
        return hourlyRate;
    }
    
    public void setHourlyRate(Integer hourlyRate) {
        this.hourlyRate = hourlyRate;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
}
