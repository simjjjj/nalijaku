package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.CategoryCreateRequest;
import com.nallijaku.backend.dto.CategoryResponse;
import com.nallijaku.backend.entity.Category;
import com.nallijaku.backend.exception.CategoryHasResourcesException;
import com.nallijaku.backend.repository.CategoryRepository;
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
@DisplayName("CategoryService 테스트")
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private LearningMaterialRepository learningMaterialRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("드론");
        category.setDisplayOrder(0);
    }

    @Test
    @DisplayName("전체 카테고리 조회")
    void getAllCategories() {
        // given
        Category category2 = new Category();
        category2.setId(2L);
        category2.setName("AI");
        category2.setDisplayOrder(1);

        when(categoryRepository.findAllByOrderByDisplayOrderAsc())
            .thenReturn(Arrays.asList(category, category2));

        // when
        List<CategoryResponse> result = categoryService.getAllCategories();

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("드론");
        assertThat(result.get(1).getName()).isEqualTo("AI");
    }

    @Test
    @DisplayName("카테고리 생성")
    void createCategory() {
        // given
        CategoryCreateRequest request = new CategoryCreateRequest("창업");
        when(categoryRepository.count()).thenReturn(2L);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        // when
        CategoryResponse result = categoryService.createCategory(request);

        // then
        assertThat(result).isNotNull();
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("카테고리 삭제 성공")
    void deleteCategory_Success() {
        // given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(learningMaterialRepository.countByCategoryId(1L)).thenReturn(0L);

        // when
        categoryService.deleteCategory(1L);

        // then
        verify(categoryRepository).delete(category);
    }

    @Test
    @DisplayName("카테고리 삭제 실패 - 학습자료 존재")
    void deleteCategory_HasResources() {
        // given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(learningMaterialRepository.countByCategoryId(1L)).thenReturn(5L);

        // when & then
        assertThatThrownBy(() -> categoryService.deleteCategory(1L))
            .isInstanceOf(CategoryHasResourcesException.class)
            .hasMessageContaining("5개의 학습자료가 있어 삭제할 수 없습니다");
    }

    @Test
    @DisplayName("카테고리 삭제 실패 - 존재하지 않는 카테고리")
    void deleteCategory_NotFound() {
        // given
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> categoryService.deleteCategory(999L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("카테고리를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("카테고리 수정")
    void updateCategory() {
        // given
        CategoryCreateRequest request = new CategoryCreateRequest("드론 교육");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        // when
        CategoryResponse result = categoryService.updateCategory(1L, request);

        // then
        assertThat(result).isNotNull();
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("카테고리 수정 실패 - 존재하지 않는 카테고리")
    void updateCategory_NotFound() {
        // given
        CategoryCreateRequest request = new CategoryCreateRequest("드론 교육");
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> categoryService.updateCategory(999L, request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("카테고리를 찾을 수 없습니다");
    }
}
