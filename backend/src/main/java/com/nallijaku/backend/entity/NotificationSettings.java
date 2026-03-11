package com.nallijaku.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 알림 설정 엔티티
 */
@Entity
@Table(name = "notification_settings")
public class NotificationSettings {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;
    
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;
    
    @Column(name = "lecture_reminder", nullable = false)
    private Boolean lectureReminder = true;
    
    @Column(name = "lecture_reminder_time", nullable = false)
    private Integer lectureReminderTime = 10; // 분 단위
    
    @Column(name = "settlement_notification", nullable = false)
    private Boolean settlementNotification = true;
    
    @Column(name = "notice_notification", nullable = false)
    private Boolean noticeNotification = true;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // 기본 생성자
    public NotificationSettings() {}
    
    // 생성자
    public NotificationSettings(Long userId) {
        this.userId = userId;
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}