package com.nallijaku.backend.exception;

/**
 * 카테고리에 학습자료가 있어서 삭제할 수 없을 때 발생하는 예외
 */
public class CategoryHasResourcesException extends RuntimeException {
    
    private final long resourceCount;
    
    public CategoryHasResourcesException(String message, long resourceCount) {
        super(message);
        this.resourceCount = resourceCount;
    }
    
    public long getResourceCount() {
        return resourceCount;
    }
}
