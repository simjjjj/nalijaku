package com.nallijaku.backend.dto;

import jakarta.validation.constraints.Pattern;

/**
 * 사용자 정보 수정 요청 DTO
 */
public class UserUpdateRequest {
    
    @Pattern(regexp = "^[0-9]{10,11}$", message = "연락처는 10-11자리 숫자만 입력 가능합니다")
    private String phone;
    
    // 기본 생성자
    public UserUpdateRequest() {}
    
    // 생성자
    public UserUpdateRequest(String phone) {
        this.phone = phone;
    }
    
    // Getters and Setters
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
}