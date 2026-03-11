package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.NotificationSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 알림 설정 Repository
 */
@Repository
public interface NotificationSettingsRepository extends JpaRepository<NotificationSettings, Long> {
    
    /**
     * 사용자 ID로 알림 설정 조회
     */
    Optional<NotificationSettings> findByUserId(Long userId);
    
    /**
     * 사용자 ID로 알림 설정 삭제
     */
    void deleteByUserId(Long userId);
}