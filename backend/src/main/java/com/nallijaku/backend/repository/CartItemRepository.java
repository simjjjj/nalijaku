package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    /**
     * 사용자별 장바구니 아이템 조회
     */
    List<CartItem> findByUserId(Long userId);
    
    /**
     * 특정 사용자의 특정 강좌 장바구니 존재 여부 확인
     */
    Optional<CartItem> findByUserIdAndLearningMaterialId(Long userId, Long learningMaterialId);
    
    /**
     * 사용자별 장바구니 아이템 개수
     */
    long countByUserId(Long userId);
    
    /**
     * 사용자별 장바구니 전체 삭제
     */
    void deleteByUserId(Long userId);
}
