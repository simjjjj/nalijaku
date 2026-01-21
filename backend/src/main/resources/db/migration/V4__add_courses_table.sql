-- ========================================
-- V4: courses 테이블 추가 및 learning_materials 관계 설정
-- 작성일: 2026-01-21
-- 설명: 코스 개념 도입, 여러 학습자료를 하나의 코스로 묶음
-- ========================================

-- 1. courses 테이블 생성
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '코스 제목',
    description TEXT COMMENT '코스 설명',
    category VARCHAR(50) NOT NULL COMMENT '카테고리 (창업/드론/AI/환경)',
    thumbnail VARCHAR(255) COMMENT '썸네일 이미지 경로',
    instructor VARCHAR(50) COMMENT '강사명',
    difficulty VARCHAR(20) COMMENT '난이도 (초급/중급/고급)',
    duration VARCHAR(20) COMMENT '총 차시 (예: 8차시)',
    display_order INT DEFAULT 0 COMMENT '표시 순서',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. learning_materials 테이블에 course 관계 추가
ALTER TABLE learning_materials 
ADD COLUMN course_id BIGINT NULL COMMENT '코스 ID (선택적)',
ADD COLUMN order_in_course INT NULL COMMENT '코스 내 순서',
ADD CONSTRAINT fk_learning_materials_course 
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE SET NULL;

-- 3. 인덱스 추가
CREATE INDEX idx_learning_materials_course_id ON learning_materials(course_id);
CREATE INDEX idx_learning_materials_order_in_course ON learning_materials(order_in_course);
