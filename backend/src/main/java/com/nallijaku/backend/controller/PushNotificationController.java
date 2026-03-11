package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.NotificationSendRequest;
import com.nallijaku.backend.dto.NotificationSettingsRequest;
import com.nallijaku.backend.dto.PushSubscriptionRequest;
import com.nallijaku.backend.entity.NotificationSettings;
import com.nallijaku.backend.entity.PushSubscription;
import com.nallijaku.backend.repository.NotificationSettingsRepository;
import com.nallijaku.backend.repository.PushSubscriptionRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * Push 알림 컨트롤러
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class PushNotificationController {
    
    @Autowired
    private PushSubscriptionRepository pushSubscriptionRepository;
    
    @Autowired
    private NotificationSettingsRepository notificationSettingsRepository;
    
    /**
     * Push 구독 정보 저장
     * POST /api/push-subscriptions
     */
    @PostMapping("/push-subscriptions")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> savePushSubscription(
            @Valid @RequestBody PushSubscriptionRequest request) {
        
        // 기존 구독 정보 삭제 (사용자당 하나만 유지)
        pushSubscriptionRepository.deleteByUserId(request.getUserId());
        
        // 새 구독 정보 저장
        PushSubscription subscription = new PushSubscription(
            request.getUserId(), 
            request.getSubscription()
        );
        pushSubscriptionRepository.save(subscription);
        
        return ResponseEntity.ok(ApiResponse.success("구독 정보가 저장되었습니다."));
    }
    
    /**
     * 알림 설정 저장
     * PUT /api/users/{userId}/notification-settings
     */
    @PutMapping("/users/{userId}/notification-settings")
    @Transactional
    public ResponseEntity<ApiResponse<NotificationSettings>> saveNotificationSettings(
            @PathVariable Long userId,
            @Valid @RequestBody NotificationSettingsRequest request) {
        
        NotificationSettings settings = notificationSettingsRepository.findByUserId(userId)
                .orElse(new NotificationSettings(userId));
        
        settings.setEnabled(request.getEnabled());
        settings.setLectureReminder(request.getLectureReminder());
        settings.setLectureReminderTime(request.getLectureReminderTime());
        settings.setSettlementNotification(request.getSettlementNotification());
        settings.setNoticeNotification(request.getNoticeNotification());
        
        NotificationSettings savedSettings = notificationSettingsRepository.save(settings);
        
        return ResponseEntity.ok(ApiResponse.success("알림 설정이 저장되었습니다.", savedSettings));
    }
    
    /**
     * 알림 설정 조회
     * GET /api/users/{userId}/notification-settings
     */
    @GetMapping("/users/{userId}/notification-settings")
    public ResponseEntity<ApiResponse<NotificationSettings>> getNotificationSettings(
            @PathVariable Long userId) {
        
        NotificationSettings settings = notificationSettingsRepository.findByUserId(userId)
                .orElse(new NotificationSettings(userId));
        
        return ResponseEntity.ok(ApiResponse.success("알림 설정 조회 성공", settings));
    }
    
    /**
     * 알림 발송 (백엔드에서 실행)
     * POST /api/notifications/send
     */
    @PostMapping("/notifications/send")
    public ResponseEntity<ApiResponse<Void>> sendNotification(
            @Valid @RequestBody NotificationSendRequest request) {
        
        // TODO: 실제 Push 알림 발송 로직 구현
        // 1. 사용자의 구독 정보 조회
        // 2. 알림 설정 확인
        // 3. Web Push 라이브러리를 사용하여 알림 발송
        
        System.out.println("=== 알림 발송 요청 ===");
        System.out.println("사용자 ID: " + request.getUserId());
        System.out.println("제목: " + request.getTitle());
        System.out.println("내용: " + request.getBody());
        System.out.println("데이터: " + request.getData());
        
        return ResponseEntity.ok(ApiResponse.success("알림이 발송되었습니다."));
    }
}