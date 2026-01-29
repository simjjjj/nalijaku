package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.CartItemResponse;
import com.nallijaku.backend.entity.CartItem;
import com.nallijaku.backend.entity.Category;
import com.nallijaku.backend.entity.LearningMaterial;
import com.nallijaku.backend.repository.CartItemRepository;
import com.nallijaku.backend.repository.LearningMaterialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartService 테스트")
class CartServiceTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private LearningMaterialRepository learningMaterialRepository;

    @InjectMocks
    private CartService cartService;

    private CartItem cartItem;
    private LearningMaterial learningMaterial;
    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("드론");

        learningMaterial = new LearningMaterial();
        learningMaterial.setId(1L);
        learningMaterial.setTitle("드론 기초 강좌");
        learningMaterial.setCategory(category);
        learningMaterial.setInstructor("홍길동");
        learningMaterial.setImage("/images/drone.jpg");
        learningMaterial.setPrice(50000);
        learningMaterial.setDuration("8차시");
        learningMaterial.setLevel("초급");

        cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setUserId(1L);
        cartItem.setLearningMaterialId(1L);
    }

    @Test
    @DisplayName("장바구니에 아이템 추가 성공")
    void addToCart_Success() {
        // given
        when(cartItemRepository.findByUserIdAndLearningMaterialId(1L, 1L))
            .thenReturn(Optional.empty());
        when(learningMaterialRepository.findById(1L))
            .thenReturn(Optional.of(learningMaterial));
        when(cartItemRepository.save(any(CartItem.class)))
            .thenReturn(cartItem);

        // when
        CartItemResponse result = cartService.addToCart(1L, 1L);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("드론 기초 강좌");
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    @DisplayName("장바구니에 아이템 추가 실패 - 이미 존재")
    void addToCart_AlreadyExists() {
        // given
        when(cartItemRepository.findByUserIdAndLearningMaterialId(1L, 1L))
            .thenReturn(Optional.of(cartItem));

        // when & then
        assertThatThrownBy(() -> cartService.addToCart(1L, 1L))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("이미 장바구니에 담긴 강좌입니다");
    }

    @Test
    @DisplayName("장바구니에 아이템 추가 실패 - 강좌 없음")
    void addToCart_MaterialNotFound() {
        // given
        when(cartItemRepository.findByUserIdAndLearningMaterialId(1L, 999L))
            .thenReturn(Optional.empty());
        when(learningMaterialRepository.findById(999L))
            .thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> cartService.addToCart(1L, 999L))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("강좌를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("장바구니 목록 조회")
    void getCartItems() {
        // given
        when(cartItemRepository.findByUserId(1L))
            .thenReturn(Arrays.asList(cartItem));
        when(learningMaterialRepository.findById(1L))
            .thenReturn(Optional.of(learningMaterial));

        // when
        List<CartItemResponse> result = cartService.getCartItems(1L);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("드론 기초 강좌");
    }

    @Test
    @DisplayName("장바구니 아이템 개수 조회")
    void getCartCount() {
        // given
        when(cartItemRepository.countByUserId(1L)).thenReturn(3L);

        // when
        long result = cartService.getCartCount(1L);

        // then
        assertThat(result).isEqualTo(3L);
    }

    @Test
    @DisplayName("장바구니에서 아이템 삭제 성공")
    void removeFromCart_Success() {
        // given
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));

        // when
        cartService.removeFromCart(1L, 1L);

        // then
        verify(cartItemRepository).delete(cartItem);
    }

    @Test
    @DisplayName("장바구니에서 아이템 삭제 실패 - 권한 없음")
    void removeFromCart_Unauthorized() {
        // given
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));

        // when & then
        assertThatThrownBy(() -> cartService.removeFromCart(2L, 1L))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("권한이 없습니다");
    }

    @Test
    @DisplayName("장바구니 전체 비우기")
    void clearCart() {
        // when
        cartService.clearCart(1L);

        // then
        verify(cartItemRepository).deleteByUserId(1L);
    }
}
