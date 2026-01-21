package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.CourseCreateRequest;
import com.nallijaku.backend.dto.CourseResponse;
import com.nallijaku.backend.entity.Course;
import com.nallijaku.backend.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {
    
    @Autowired
    private CourseRepository courseRepository;
    
    /**
     * 모든 코스 조회
     */
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAllByOrderByDisplayOrderAsc().stream()
            .map(CourseResponse::new)
            .collect(Collectors.toList());
    }
    
    /**
     * 카테고리별 코스 조회
     */
    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesByCategory(String category) {
        return courseRepository.findByCategoryOrderByDisplayOrderAsc(category).stream()
            .map(CourseResponse::new)
            .collect(Collectors.toList());
    }
    
    /**
     * 코스 상세 조회
     */
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("코스를 찾을 수 없습니다: " + id));
        return new CourseResponse(course);
    }
    
    /**
     * 코스 생성 (multipart/form-data)
     */
    @Transactional
    public CourseResponse createCourse(String title, String description, String category, 
                                      String thumbnailPath, String difficulty, String duration) {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setCategory(category);
        course.setThumbnail(thumbnailPath);
        course.setDifficulty(difficulty);
        course.setDuration(duration);
        
        // 표시 순서 자동 설정
        long count = courseRepository.count();
        course.setDisplayOrder((int) count);
        
        Course saved = courseRepository.save(course);
        return new CourseResponse(saved);
    }
    
    /**
     * 코스 수정 (multipart/form-data)
     */
    @Transactional
    public CourseResponse updateCourse(Long id, String title, String description, String category,
                                      String thumbnailPath, String difficulty, String duration) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("코스를 찾을 수 없습니다: " + id));
        
        if (title != null) course.setTitle(title);
        if (description != null) course.setDescription(description);
        if (category != null) course.setCategory(category);
        if (thumbnailPath != null) course.setThumbnail(thumbnailPath);
        if (difficulty != null) course.setDifficulty(difficulty);
        if (duration != null) course.setDuration(duration);
        
        Course updated = courseRepository.save(course);
        return new CourseResponse(updated);
    }
    
    /**
     * 코스 삭제
     */
    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("코스를 찾을 수 없습니다: " + id));
        
        courseRepository.delete(course);
    }
}
