package com.nallijaku.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 강사 엔티티
 * 드론 교육 강사 정보
 */
@Entity
@Table(name = "instructors")
public class Instructor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", unique = true)
    private Long userId;
    
    @NotBlank(message = "강사명은 필수입니다")
    @Size(max = 50, message = "강사명은 50자 이하여야 합니다")
    @Column(nullable = false, length = 50)
    private String name;
    
    @NotBlank(message = "지역은 필수입니다")
    @Size(max = 20, message = "지역은 20자 이하여야 합니다")
    @Column(nullable = false, length = 20)
    private String region;
    
    @Size(max = 50, message = "카테고리는 50자 이하여야 합니다")
    @Column(length = 50)
    private String category;
    
    @Size(max = 200, message = "부제목은 200자 이하여야 합니다")
    @Column(length = 200)
    private String subtitle;
    
    @Size(max = 500, message = "이미지 URL은 500자 이하여야 합니다")
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    
    @Column(name = "profile_description", columnDefinition = "TEXT")
    private String profileDescription;
    
    @Column(columnDefinition = "TEXT")
    private String curriculum;
    
    // 학력 정보 (텍스트 형식)
    @Column(columnDefinition = "TEXT")
    private String education;
    
    // 자격증 정보 (텍스트 형식)
    @Column(columnDefinition = "TEXT")
    private String certificates;
    
    // 경력 정보 (텍스트 형식)
    @Column(columnDefinition = "TEXT")
    private String experience;
    
    // 수상 정보 (텍스트 형식)
    @Column(columnDefinition = "TEXT")
    private String awards;
    
    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;
    
    @Column(name = "hourly_rate")
    private Integer hourlyRate = 0;
    
    @Size(max = 50, message = "은행명은 50자 이하여야 합니다")
    @Column(name = "bank_name", length = 50)
    private String bankName;
    
    @Size(max = 50, message = "계좌번호는 50자 이하여야 합니다")
    @Column(name = "account_number", length = 50)
    private String accountNumber;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // 기본 생성자
    public Instructor() {}
    
    // 생성자
    public Instructor(String name, String region, String subtitle, String imageUrl, Boolean isFeatured) {
        this.name = name;
        this.region = region;
        this.subtitle = subtitle;
        this.imageUrl = imageUrl;
        this.isFeatured = isFeatured;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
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
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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
