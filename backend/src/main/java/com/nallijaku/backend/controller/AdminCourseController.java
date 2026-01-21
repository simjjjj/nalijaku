package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.CourseResponse;
import com.nallijaku.backend.service.CourseService;
import com.nallijaku.backend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 관리자용 코스 관리 API
 */
@RestController
@RequestMapping("/admin/courses")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminCourseController {
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    /**
     * POST /api/admin/courses
     * 코스 생성 (multipart/form-data)
     */
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("category") String category,
            @RequestParam("thumbnail") MultipartFile thumbnail,
            @RequestParam(value = "difficulty", required = false) String difficulty,
            @RequestParam(value = "duration", required = false) String duration) {
        try {
            // 썸네일 이미지 저장
            String thumbnailPath = fileStorageService.storeFile(thumbnail, "courses");
            
            CourseResponse course = courseService.createCourse(
                title, description, category, thumbnailPath, difficulty, duration
            );
            return ResponseEntity.ok(
                new ApiResponse<>(true, "코스가 생성되었습니다", course)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, e.getMessage(), null)
            );
        }
    }
    
    /**
     * PUT /api/admin/courses/{id}
     * 코스 수정 (multipart/form-data)
     */
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long id,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "thumbnail", required = false) MultipartFile thumbnail,
            @RequestParam(value = "difficulty", required = false) String difficulty,
            @RequestParam(value = "duration", required = false) String duration) {
        try {
            String thumbnailPath = null;
            if (thumbnail != null && !thumbnail.isEmpty()) {
                thumbnailPath = fileStorageService.storeFile(thumbnail, "courses");
            }
            
            CourseResponse course = courseService.updateCourse(
                id, title, description, category, thumbnailPath, difficulty, duration
            );
            return ResponseEntity.ok(
                new ApiResponse<>(true, "코스가 수정되었습니다", course)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, e.getMessage(), null)
            );
        }
    }
    
    /**
     * DELETE /api/admin/courses/{id}
     * 코스 삭제
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        try {
            courseService.deleteCourse(id);
            return ResponseEntity.ok(
                new ApiResponse<>(true, "코스가 삭제되었습니다", null)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, e.getMessage(), null)
            );
        }
    }
}
