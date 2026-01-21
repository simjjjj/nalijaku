-- 카테고리 계층 구조 제거 및 Course 테이블 생성
-- 1단계: parent_id 컬럼 삭제
-- 2단계: Course 테이블 생성

-- ========================================
-- 1단계: 카테고리 계층 구조 제거
-- ========================================

-- 1. 먼저 서브카테고리를 사용하는 learning_materials가 있는지 확인
SELECT lm.id, lm.title, c.name as category_name, c.parent_id
FROM learning_materials lm
JOIN categories c ON lm.category_id = c.id
WHERE c.parent_id IS NOT NULL;

-- 2. 서브카테고리를 사용하는 learning_materials를 부모 카테고리로 업데이트
UPDATE learning_materials lm
JOIN categories c ON lm.category_id = c.id
SET lm.category_id = c.parent_id
WHERE c.parent_id IS NOT NULL;

-- 3. 서브카테고리 삭제 (parent_id가 NULL이 아닌 카테고리)
DELETE FROM categories WHERE parent_id IS NOT NULL;

-- 4. 외래키 제약조건 삭제 (존재하는 경우)
SET @constraint_name = (
    SELECT CONSTRAINT_NAME 
    FROM information_schema.KEY_COLUMN_USAGE 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 'categories' 
    AND COLUMN_NAME = 'parent_id'
    AND REFERENCED_TABLE_NAME IS NOT NULL
    LIMIT 1
);

SET @sql = IF(@constraint_name IS NOT NULL, 
    CONCAT('ALTER TABLE categories DROP FOREIGN KEY ', @constraint_name), 
    'SELECT "No foreign key constraint found" as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 5. parent_id 컬럼 삭제 (존재하는 경우)
SET @col_exists = (
    SELECT COUNT(*) 
    FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 'categories' 
    AND COLUMN_NAME = 'parent_id'
);

SET @sql = IF(@col_exists > 0, 
    'ALTER TABLE categories DROP COLUMN parent_id', 
    'SELECT "parent_id column does not exist" as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 6. 결과 확인
SELECT * FROM categories ORDER BY display_order;

-- ========================================
-- 2단계: Course 테이블 생성
-- ========================================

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

-- 3. learning_materials 테이블에 course 관련 컬럼 추가
ALTER TABLE learning_materials 
ADD COLUMN IF NOT EXISTS course_id BIGINT COMMENT '코스 ID',
ADD COLUMN IF NOT EXISTS order_in_course INT COMMENT '코스 내 순서',
ADD INDEX IF NOT EXISTS idx_course_id (course_id),
ADD CONSTRAINT fk_learning_materials_course 
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE SET NULL;

-- 4. 결과 확인
SHOW CREATE TABLE courses;
SHOW CREATE TABLE learning_materials;

