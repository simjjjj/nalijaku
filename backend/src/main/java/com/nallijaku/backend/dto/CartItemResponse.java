package com.nallijaku.backend.dto;

import java.time.LocalDateTime;

/**
 * 장바구니 아이템 응답 DTO
 */
public class CartItemResponse {
    private Long id;
    private Long userId;
    private Long learningMaterialId;
    private String title;
    private String category;
    private String instructor;
    private String imageUrl;
    private Integer price;
    private String duration;
    private String level;
    private LocalDateTime addedAt;
    
    public CartItemResponse() {}
    
    public CartItemResponse(Long id, Long userId, Long learningMaterialId, String title, 
                           String category, String instructor, String imageUrl, Integer price,
                           String duration, String level, LocalDateTime addedAt) {
        this.id = id;
        this.userId = userId;
        this.learningMaterialId = learningMaterialId;
        this.title = title;
        this.category = category;
        this.instructor = instructor;
        this.imageUrl = imageUrl;
        this.price = price;
        this.duration = duration;
        this.level = level;
        this.addedAt = addedAt;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public Long getLearningMaterialId() { return learningMaterialId; }
    public void setLearningMaterialId(Long learningMaterialId) { this.learningMaterialId = learningMaterialId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
    
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    
    public LocalDateTime getAddedAt() { return addedAt; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }
}
