package com.nallijaku.backend.dto;

/**
 * 강사 목록 응답 DTO
 */
public class InstructorResponse {
    private Long id;
    private Long userId;
    private String name;
    private String region;
    private String subtitle;
    private String imageUrl;
    private Boolean isFeatured;
    
    // 기본 생성자
    public InstructorResponse() {}
    
    // 생성자
    public InstructorResponse(Long id, Long userId, String name, String region, String subtitle, String imageUrl, Boolean isFeatured) {
        this.id = id;
        this.userId = userId;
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
    
    public Boolean getIsFeatured() {
        return isFeatured;
    }
    
    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }
}
