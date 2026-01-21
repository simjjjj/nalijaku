package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.CourseResponse;
import com.nallijaku.backend.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 코스 조회 API (공개)
 */
@RestController
@RequestMapping("/courses")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class CourseController {
    
    @Autowired
    private CourseService courseService;
    
    /**
     * GET /api/courses
     * 전체 코스 목록 조회
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllCourses(
            @RequestParam(required = false) String category) {
        
        List<CourseResponse> courses;
        
        if (category != null && !category.trim().isEmpty()) {
            courses = courseService.getCoursesByCategory(category);
        } else {
            courses = courseService.getAllCourses();
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("courses", courses);
        
        return ResponseEntity.ok(
            new ApiResponse<>(true, "코스 목록을 조회했습니다", data)
        );
    }
    
    /**
     * GET /api/courses/{id}
     * 코스 상세 조회 (포함된 학습자료 목록)
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable Long id) {
        try {
            CourseResponse course = courseService.getCourseById(id);
            return ResponseEntity.ok(
                new ApiResponse<>(true, "코스를 조회했습니다", course)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, e.getMessage(), null)
            );
        }
    }
}
