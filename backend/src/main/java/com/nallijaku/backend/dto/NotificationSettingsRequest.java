package com.nallijaku.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 알림 설정 요청 DTO
 */
public class NotificationSettingsRequest {
    
    @NotNull(message = "알림 활성화 여부는 필수입니다")
    private Boolean enabled;
    
    @NotNull(message = "수업 알림 여부는 필수입니다")
    private Boolean lectureReminder;
    
    @NotNull(message = "수업 알림 시간은 필수입니다")
    @Min(value = 1, message = "수업 알림 시간은 최소 1분 이상이어야 합니다")
    private Integer lectureReminderTime;
    
    @NotNull(message = "정산 알림 여부는 필수입니다")
    private Boolean settlementNotification;
    
    @NotNull(message = "공지사항 알림 여부는 필수입니다")
    private Boolean noticeNotification;
    
    // 기본 생성자
    public NotificationSettingsRequest() {}
    
    // 생성자
    public NotificationSettingsRequest(Boolean enabled, Boolean lectureReminder, Integer lectureReminderTime, 
                                     Boolean settlementNotification, Boolean noticeNotification) {
        this.enabled = enabled;
        this.lectureReminder = lectureReminder;
        this.lectureReminderTime = lectureReminderTime;
        this.settlementNotification = settlementNotification;
        this.noticeNotification = noticeNotification;
    }
    
    // Getters and Setters
    public Boolean getEnabled() {
        return enabled;
    }
    
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
    
    public Boolean getLectureReminder() {
        return lectureReminder;
    }
    
    public void setLectureReminder(Boolean lectureReminder) {
        this.lectureReminder = lectureReminder;
    }
    
    public Integer getLectureReminderTime() {
        return lectureReminderTime;
    }
    
    public void setLectureReminderTime(Integer lectureReminderTime) {
        this.lectureReminderTime = lectureReminderTime;
    }
    
    public Boolean getSettlementNotification() {
        return settlementNotification;
    }
    
    public void setSettlementNotification(Boolean settlementNotification) {
        this.settlementNotification = settlementNotification;
    }
    
    public Boolean getNoticeNotification() {
        return noticeNotification;
    }
    
    public void setNoticeNotification(Boolean noticeNotification) {
        this.noticeNotification = noticeNotification;
    }
}