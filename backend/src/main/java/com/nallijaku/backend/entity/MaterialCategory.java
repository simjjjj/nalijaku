package com.nallijaku.backend.entity;

/**
 * 학습자료 카테고리 Enum
 * 전체, 창업, 드론, AI, 환경
 */
public enum MaterialCategory {
    ALL("전체"),
    STARTUP("창업"),
    DRONE("드론"),
    AI("AI"),
    ENVIRONMENT("환경");
    
    private final String displayName;
    
    MaterialCategory(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * displayName으로 Enum 찾기
     */
    public static MaterialCategory fromDisplayName(String displayName) {
        for (MaterialCategory category : MaterialCategory.values()) {
            if (category.displayName.equals(displayName)) {
                return category;
            }
        }
        throw new IllegalArgumentException("유효하지 않은 카테고리입니다: " + displayName);
    }
}
