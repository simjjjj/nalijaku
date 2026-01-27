package com.nallijaku.backend.exception;

/**
 * 콘텐츠를 찾을 수 없을 때 발생하는 예외
 */
public class LessonNotFoundException extends RuntimeException {
    public LessonNotFoundException(String message) {
        super(message);
    }
    
    public LessonNotFoundException(Long courseId, Integer order) {
        super("콘텐츠를 찾을 수 없습니다. 강좌 ID: " + courseId + ", 순서: " + order);
    }
}
