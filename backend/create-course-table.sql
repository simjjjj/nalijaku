-- Course 테이블 생성

CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '코스 제목',
    description TEXT COMMENT '코스 설명',
    category VARCHAR(50) NOT NULL COMMENT '카테고리 (창업/드론/AI/환경)',
    thumbnail VARCHAR(255) COMMENT '썸네일 이미지',
    instructor VARCHAR(50) COMMENT '강사명',
    difficulty VARCHAR(20) COMMENT '난이도 (초급/중급/고급)',
    duration VARCHAR(20) COMMENT '총 차시 (예: 8차시)',
    display_order INT DEFAULT 0 COMMENT '표시 순서',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_instructor (instructor),
    INDEX idx_difficulty (difficulty),
    INDEX idx_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='코스 테이블';

-- learning_materials 테이블에 course 관련 컬럼 추가
ALTER TABLE learning_materials 
ADD COLUMN course_id BIGINT COMMENT '코스 ID',
ADD COLUMN order_in_course INT COMMENT '코스 내 순서';

-- 인덱스 추가
ALTER TABLE learning_materials 
ADD INDEX idx_course_id (course_id);

-- 외래키 추가
ALTER TABLE learning_materials 
ADD CONSTRAINT fk_learning_materials_course 
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE SET NULL;

-- 결과 확인
SHOW CREATE TABLE courses;
SELECT COUNT(*) as course_count FROM courses;
DESCRIBE learning_materials;
