package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.PushSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Push 구독 정보 Repository
 */
@Repository
public interface PushSubscriptionRepository extends JpaRepository<PushSubscription, Long> {
    
    /**
     * 사용자 ID로 구독 정보 조회
     */
    List<PushSubscription> findByUserId(Long userId);
    
    /**
     * 사용자 ID로 구독 정보 조회 (단일)
     */
    Optional<PushSubscription> findFirstByUserId(Long userId);
    
    /**
     * 사용자 ID로 구독 정보 삭제
     */
    void deleteByUserId(Long userId);
}