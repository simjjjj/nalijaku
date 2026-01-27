package com.nallijaku.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 콘텐츠 순서 변경 요청 DTO
 */
public class LessonReorderRequest {
    
    @NotEmpty(message = "순서 정보는 필수입니다")
    @Valid
    private List<OrderItem> orders;
    
    public List<OrderItem> getOrders() {
        return orders;
    }
    
    public void setOrders(List<OrderItem> orders) {
        this.orders = orders;
    }
    
    /**
     * 개별 순서 항목
     */
    public static class OrderItem {
        @NotNull(message = "콘텐츠 ID는 필수입니다")
        private Long id;
        
        @NotNull(message = "순서는 필수입니다")
        private Integer order;
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
        
        public Integer getOrder() {
            return order;
        }
        
        public void setOrder(Integer order) {
            this.order = order;
        }
    }
}
