CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50) NOT NULL,
    thumbnail VARCHAR(255),
    instructor VARCHAR(50),
    difficulty VARCHAR(20),
    duration VARCHAR(20),
    display_order INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_instructor (instructor),
    INDEX idx_difficulty (difficulty),
    INDEX idx_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE learning_materials ADD COLUMN course_id BIGINT;
ALTER TABLE learning_materials ADD COLUMN order_in_course INT;
ALTER TABLE learning_materials ADD INDEX idx_course_id (course_id);
ALTER TABLE learning_materials ADD CONSTRAINT fk_learning_materials_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE SET NULL;

SELECT 'Course table created successfully' as status;
