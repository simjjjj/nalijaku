package com.nallijaku.backend.exception;

/**
 * 학습자료를 찾을 수 없을 때 발생하는 예외
 */
public class LearningMaterialNotFoundException extends RuntimeException {
    
    public LearningMaterialNotFoundException(String message) {
        super(message);
    }
    
    public LearningMaterialNotFoundException(Long id) {
        super("학습자료를 찾을 수 없습니다. ID: " + id);
    }
}
