package com.nallijaku.backend.dto;

import com.nallijaku.backend.entity.Category;

/**
 * 카테고리 응답 DTO
 */
public class CategoryResponse {
    private Long id;
    private String name;
    private Integer displayOrder;
    
    public CategoryResponse() {}
    
    public CategoryResponse(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.displayOrder = category.getDisplayOrder();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
