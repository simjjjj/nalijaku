package com.nallijaku.backend.dto;

/**
 * 차시 응답 DTO
 */
public class LessonResponse {
    private Long id;
    private Integer order;
    private String materials;
    private String description;
    private String pdfUrl;
    private String type;
    
    // 기본 생성자
    public LessonResponse() {}
    
    // 생성자
    public LessonResponse(Long id, Integer order, String materials, String description, String pdfUrl, String type) {
        this.id = id;
        this.order = order;
        this.materials = materials;
        this.description = description;
        this.pdfUrl = pdfUrl;
        this.type = type;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public String getPdfUrl() {
        return pdfUrl;
    }
    
    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
}
