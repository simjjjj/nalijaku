package com.nallijaku.backend.dto;

/**
 * 사용자 정보 응답 DTO
 */
public class UserResponse {
    private Long id;
    private String username;
    private String phone;
    private String email;
    private String organization;
    
    // 기본 생성자
    public UserResponse() {}
    
    // 생성자
    public UserResponse(Long id, String username, String phone, String email, String organization) {
        this.id = id;
        this.username = username;
        this.phone = phone;
        this.email = email;
        this.organization = organization;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getOrganization() {
        return organization;
    }
    
    public void setOrganization(String organization) {
        this.organization = organization;
    }
}