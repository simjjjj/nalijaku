package com.nallijaku.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Push 구독 정보 저장 요청 DTO
 */
public class PushSubscriptionRequest {
    
    @NotNull(message = "사용자 ID는 필수입니다")
    private Long userId;
    
    @NotBlank(message = "구독 정보는 필수입니다")
    private String subscription;
    
    // 기본 생성자
    public PushSubscriptionRequest() {}
    
    // 생성자
    public PushSubscriptionRequest(Long userId, String subscription) {
        this.userId = userId;
        this.subscription = subscription;
    }
    
    // Getters and Setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getSubscription() {
        return subscription;
    }
    
    public void setSubscription(String subscription) {
        this.subscription = subscription;
    }
}