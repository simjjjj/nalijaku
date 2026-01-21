package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.CategoryCreateRequest;
import com.nallijaku.backend.dto.CategoryResponse;
import com.nallijaku.backend.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 관리자용 카테고리 관리 API
 */
@RestController
@RequestMapping("/admin/categories")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminCategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * POST /api/admin/categories
     * 카테고리 생성
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CategoryCreateRequest request) {
        try {
            CategoryResponse category = categoryService.createCategory(request);
            return ResponseEntity.ok(
                new ApiResponse<>(true, "카테고리가 생성되었습니다", category)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, e.getMessage(), null)
            );
        }
    }
    
    /**
     * PUT /api/admin/categories/{id}
     * 카테고리 수정
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryCreateRequest request) {
        try {
            CategoryResponse category = categoryService.updateCategory(id, request);
            return ResponseEntity.ok(
                new ApiResponse<>(true, "카테고리가 수정되었습니다", category)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, e.getMessage(), null)
            );
        }
    }
    
    /**
     * DELETE /api/admin/categories/{id}
     * 카테고리 삭제
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok(
                new ApiResponse<>(true, "카테고리가 삭제되었습니다", null)
            );
        } catch (com.nallijaku.backend.exception.CategoryHasResourcesException e) {
            java.util.Map<String, Object> errorData = new java.util.HashMap<>();
            errorData.put("categoryId", id);
            errorData.put("resourceCount", e.getResourceCount());
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, e.getMessage(), errorData)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, e.getMessage(), null)
            );
        }
    }
}
