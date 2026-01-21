-- 강사-강의 할당 테이블 생성
CREATE TABLE IF NOT EXISTS instructor_courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    instructor_id BIGINT NOT NULL,
    learning_material_id BIGINT NOT NULL,
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (instructor_id) REFERENCES instructors(id) ON DELETE CASCADE,
    FOREIGN KEY (learning_material_id) REFERENCES learning_materials(id) ON DELETE CASCADE,
    
    -- 중복 할당 방지
    UNIQUE KEY unique_instructor_course (instructor_id, learning_material_id),
    
    INDEX idx_instructor_id (instructor_id),
    INDEX idx_learning_material_id (learning_material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
