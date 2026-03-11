package com.nallijaku.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * 알림 발송 요청 DTO
 */
public class NotificationSendRequest {
    
    @NotNull(message = "사용자 ID는 필수입니다")
    private Long userId;
    
    @NotBlank(message = "알림 제목은 필수입니다")
    private String title;
    
    @NotBlank(message = "알림 내용은 필수입니다")
    private String body;
    
    private Map<String, Object> data; // 추가 데이터 (URL, type 등)
    
    // 기본 생성자
    public NotificationSendRequest() {}
    
    // 생성자
    public NotificationSendRequest(Long userId, String title, String body, Map<String, Object> data) {
        this.userId = userId;
        this.title = title;
        this.body = body;
        this.data = data;
    }
    
    // Getters and Setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getBody() {
        return body;
    }
    
    public void setBody(String body) {
        this.body = body;
    }
    
    public Map<String, Object> getData() {
        return data;
    }
    
    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}