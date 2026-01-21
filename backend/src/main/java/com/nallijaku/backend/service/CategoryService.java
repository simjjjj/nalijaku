package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.CategoryCreateRequest;
import com.nallijaku.backend.dto.CategoryResponse;
import com.nallijaku.backend.entity.Category;
import com.nallijaku.backend.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private com.nallijaku.backend.repository.LearningMaterialRepository learningMaterialRepository;
    
    /**
     * 전체 카테고리 조회
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();
        return categories.stream()
            .map(CategoryResponse::new)
            .collect(Collectors.toList());
    }
    
    /**
     * 카테고리 생성
     */
    @Transactional
    public CategoryResponse createCategory(CategoryCreateRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        
        // 표시 순서 자동 설정
        long count = categoryRepository.count();
        category.setDisplayOrder((int) count);
        
        Category saved = categoryRepository.save(category);
        return new CategoryResponse(saved);
    }
    
    /**
     * 카테고리 삭제
     */
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다: " + id));
        
        // 해당 카테고리에 속한 학습자료 개수 확인
        long resourceCount = learningMaterialRepository.countByCategoryId(id);
        
        if (resourceCount > 0) {
            throw new com.nallijaku.backend.exception.CategoryHasResourcesException(
                String.format("해당 카테고리에 %d개의 학습자료가 있어 삭제할 수 없습니다.", resourceCount),
                resourceCount
            );
        }
        
        categoryRepository.delete(category);
    }
    
    /**
     * 카테고리 수정
     */
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryCreateRequest request) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("카테고리를 찾을 수 없습니다: " + id));
        
        category.setName(request.getName());
        
        Category updated = categoryRepository.save(category);
        return new CategoryResponse(updated);
    }
}
