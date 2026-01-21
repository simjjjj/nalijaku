package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.CartItemResponse;
import com.nallijaku.backend.entity.CartItem;
import com.nallijaku.backend.entity.LearningMaterial;
import com.nallijaku.backend.repository.CartItemRepository;
import com.nallijaku.backend.repository.LearningMaterialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CartService {
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private LearningMaterialRepository learningMaterialRepository;
    
    /**
     * 장바구니에 아이템 추가
     */
    @Transactional
    public CartItemResponse addToCart(Long userId, Long learningMaterialId) {
        // 이미 장바구니에 있는지 확인
        Optional<CartItem> existing = cartItemRepository.findByUserIdAndLearningMaterialId(userId, learningMaterialId);
        if (existing.isPresent()) {
            throw new RuntimeException("이미 장바구니에 담긴 강좌입니다.");
        }
        
        // 강좌 존재 여부 확인
        LearningMaterial material = learningMaterialRepository.findById(learningMaterialId)
                .orElseThrow(() -> new RuntimeException("강좌를 찾을 수 없습니다."));
        
        // 장바구니에 추가
        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setLearningMaterialId(learningMaterialId);
        
        CartItem saved = cartItemRepository.save(cartItem);
        
        return toResponse(saved, material);
    }
    
    /**
     * 사용자의 장바구니 목록 조회
     */
    public List<CartItemResponse> getCartItems(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        
        return cartItems.stream()
                .map(item -> {
                    LearningMaterial material = learningMaterialRepository.findById(item.getLearningMaterialId())
                            .orElse(null);
                    return material != null ? toResponse(item, material) : null;
                })
                .filter(item -> item != null)
                .collect(Collectors.toList());
    }
    
    /**
     * 장바구니 아이템 개수 조회
     */
    public long getCartCount(Long userId) {
        return cartItemRepository.countByUserId(userId);
    }
    
    /**
     * 장바구니에서 아이템 삭제
     */
    @Transactional
    public void removeFromCart(Long userId, Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("장바구니 아이템을 찾을 수 없습니다."));
        
        if (!cartItem.getUserId().equals(userId)) {
            throw new RuntimeException("권한이 없습니다.");
        }
        
        cartItemRepository.delete(cartItem);
    }
    
    /**
     * 장바구니 전체 비우기
     */
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
    
    /**
     * CartItem + LearningMaterial을 CartItemResponse로 변환
     */
    private CartItemResponse toResponse(CartItem cartItem, LearningMaterial material) {
        return new CartItemResponse(
                cartItem.getId(),
                cartItem.getUserId(),
                material.getId(),
                material.getTitle(),
                material.getCategory() != null ? material.getCategory().getName() : "미분류", // Category 엔티티의 name 사용
                material.getInstructor(),
                material.getImage(),
                material.getPrice(),
                material.getDuration(),
                material.getLevel(),
                cartItem.getAddedAt()
        );
    }
}
