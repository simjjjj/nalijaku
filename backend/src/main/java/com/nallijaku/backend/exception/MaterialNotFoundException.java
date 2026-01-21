package com.nallijaku.backend.exception;

public class MaterialNotFoundException extends RuntimeException {
    public MaterialNotFoundException(String message) {
        super(message);
    }
    
    public MaterialNotFoundException(Long id) {
        super("학습자료를 찾을 수 없습니다. ID: " + id);
    }
}
