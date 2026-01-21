package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.CartItemResponse;
import com.nallijaku.backend.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 장바구니 컨트롤러
 */
@RestController
@RequestMapping("/cart")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    /**
     * 장바구니에 강좌 추가
     * POST /api/cart
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CartItemResponse>> addToCart(
            @RequestParam Long userId,
            @RequestParam Long learningMaterialId) {
        
        try {
            CartItemResponse cartItem = cartService.addToCart(userId, learningMaterialId);
            return ResponseEntity.ok(ApiResponse.success("장바구니에 추가되었습니다.", cartItem));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 사용자의 장바구니 목록 조회
     * GET /api/cart?userId=1
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCartItems(@RequestParam Long userId) {
        List<CartItemResponse> items = cartService.getCartItems(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("items", items);
        data.put("count", items.size());
        
        return ResponseEntity.ok(ApiResponse.success("장바구니 조회 성공", data));
    }
    
    /**
     * 장바구니 아이템 개수 조회
     * GET /api/cart/count?userId=1
     */
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCartCount(@RequestParam Long userId) {
        long count = cartService.getCartCount(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);
        
        return ResponseEntity.ok(ApiResponse.success("장바구니 개수 조회 성공", data));
    }
    
    /**
     * 장바구니에서 아이템 삭제
     * DELETE /api/cart/{id}?userId=1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(
            @PathVariable Long id,
            @RequestParam Long userId) {
        
        try {
            cartService.removeFromCart(userId, id);
            return ResponseEntity.ok(ApiResponse.success("장바구니에서 삭제되었습니다."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 장바구니 전체 비우기
     * DELETE /api/cart?userId=1
     */
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(@RequestParam Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponse.success("장바구니가 비워졌습니다."));
    }
}
