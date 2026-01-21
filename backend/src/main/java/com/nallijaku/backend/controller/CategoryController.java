package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.CategoryResponse;
import com.nallijaku.backend.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 카테고리 조회 API (공개)
 */
@RestController
@RequestMapping("/categories")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * GET /api/categories
     * 전체 카테고리 조회
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllCategories() {
        List<CategoryResponse> categories = categoryService.getAllCategories();
        
        Map<String, Object> data = new HashMap<>();
        data.put("categories", categories);
        
        return ResponseEntity.ok(
            new ApiResponse<>(true, "카테고리 목록을 조회했습니다", data)
        );
    }
}
