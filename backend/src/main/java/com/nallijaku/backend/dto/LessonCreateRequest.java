package com.nallijaku.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 콘텐츠 생성 요청 DTO
 */
public class LessonCreateRequest {
    
    // order는 선택 필드 - 없으면 자동으로 마지막 순서로 추가
    private Integer order;
    
    @NotBlank(message = "준비물은 필수입니다")
    private String materials;
    
    @NotBlank(message = "설명은 필수입니다")
    private String description;
    
    private String type = "이론"; // 기본값: 이론 (선택 필드)
    
    // 기본 생성자
    public LessonCreateRequest() {}
    
    // Getters and Setters
    public Integer getOrder() {
        return order;
    }
    
    public void setOrder(Integer order) {
        this.order = order;
    }
    
    public String getMaterials() {
        return materials;
    }
    
    public void setMaterials(String materials) {
        this.materials = materials;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
}
