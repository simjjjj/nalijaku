package com.nallijaku.backend.exception;

/**
 * 강사를 찾을 수 없을 때 발생하는 예외
 */
public class InstructorNotFoundException extends RuntimeException {
    public InstructorNotFoundException(String message) {
        super(message);
    }
    
    public InstructorNotFoundException(Long id) {
        super("강사를 찾을 수 없습니다. ID: " + id);
    }
}
