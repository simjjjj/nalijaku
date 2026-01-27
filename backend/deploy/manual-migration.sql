-- ========================================
-- 수동 마이그레이션: V4, V5 적용
-- 실행 전 반드시 백업!
-- ========================================

USE nallijaku_prod_db;

-- ========================================
-- V4: courses 테이블 추가
-- ========================================

-- 1. courses 테이블 생성 (이미 존재하면 스킵)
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

-- 2. learning_materials에 course_id 컬럼 추가 (이미 존재하면 스킵)
SET @col_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'nallijaku_prod_db' 
    AND TABLE_NAME = 'learning_materials' 
    AND COLUMN_NAME = 'course_id'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE learning_materials ADD COLUMN course_id BIGINT NULL COMMENT "코스 ID (선택적)"',
    'SELECT "course_id column already exists" AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. learning_materials에 order_in_course 컬럼 추가 (이미 존재하면 스킵)
SET @col_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'nallijaku_prod_db' 
    AND TABLE_NAME = 'learning_materials' 
    AND COLUMN_NAME = 'order_in_course'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE learning_materials ADD COLUMN order_in_course INT NULL COMMENT "코스 내 순서"',
    'SELECT "order_in_course column already exists" AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 외래키 추가 (이미 존재하면 스킵)
SET @fk_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS 
    WHERE TABLE_SCHEMA = 'nallijaku_prod_db' 
    AND TABLE_NAME = 'learning_materials' 
    AND CONSTRAINT_NAME = 'fk_learning_materials_course'
);

SET @sql = IF(@fk_exists = 0,
    'ALTER TABLE learning_materials ADD CONSTRAINT fk_learning_materials_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE SET NULL',
    'SELECT "Foreign key already exists" AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 5. 인덱스 추가 (이미 존재하면 스킵)
SET @idx_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'nallijaku_prod_db' 
    AND TABLE_NAME = 'learning_materials' 
    AND INDEX_NAME = 'idx_learning_materials_course_id'
);

SET @sql = IF(@idx_exists = 0,
    'CREATE INDEX idx_learning_materials_course_id ON learning_materials(course_id)',
    'SELECT "Index idx_learning_materials_course_id already exists" AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'nallijaku_prod_db' 
    AND TABLE_NAME = 'learning_materials' 
    AND INDEX_NAME = 'idx_learning_materials_order_in_course'
);

SET @sql = IF(@idx_exists = 0,
    'CREATE INDEX idx_learning_materials_order_in_course ON learning_materials(order_in_course)',
    'SELECT "Index idx_learning_materials_order_in_course already exists" AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ========================================
-- V5: 카테고리 계층 제거
-- ========================================

-- 1. 외래키 제약조건 제거 (존재하면)
SET @fk_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS 
    WHERE TABLE_SCHEMA = 'nallijaku_prod_db' 
    AND TABLE_NAME = 'categories' 
    AND CONSTRAINT_TYPE = 'FOREIGN KEY'
    AND CONSTRAINT_NAME LIKE '%parent%'
);

-- 외래키 이름 찾기
SET @fk_name = (
    SELECT CONSTRAINT_NAME 
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS 
    WHERE TABLE_SCHEMA = 'nallijaku_prod_db' 
    AND TABLE_NAME = 'categories' 
    AND CONSTRAINT_TYPE = 'FOREIGN KEY'
    LIMIT 1
);

SET @sql = IF(@fk_exists > 0,
    CONCAT('ALTER TABLE categories DROP FOREIGN KEY ', @fk_name),
    'SELECT "No foreign key to drop" AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. parent_id 컬럼 제거 (존재하면)
SET @col_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'nallijaku_prod_db' 
    AND TABLE_NAME = 'categories' 
    AND COLUMN_NAME = 'parent_id'
);

SET @sql = IF(@col_exists > 0,
    'ALTER TABLE categories DROP COLUMN parent_id',
    'SELECT "parent_id column does not exist" AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 서브카테고리 데이터 삭제
DELETE FROM categories 
WHERE name IN ('배송', '물류', '기초', '조종', '촬영', '머신러닝', '딥러닝', '친환경', '재생에너지');

-- ========================================
-- V6: 교육 도입 문의 테이블 추가
-- ========================================

-- 1. inquiries 테이블 생성 (이미 존재하면 스킵)
CREATE TABLE IF NOT EXISTS inquiries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    organization_name VARCHAR(100) NOT NULL COMMENT '기관명',
    contact_person VARCHAR(50) NOT NULL COMMENT '담당자명',
    phone VARCHAR(15) NOT NULL COMMENT '연락처',
    email VARCHAR(100) COMMENT '이메일',
    student_count VARCHAR(50) COMMENT '학생 수',
    preferred_date VARCHAR(100) COMMENT '희망 일정',
    message TEXT COMMENT '문의 내용',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '상태: PENDING, REVIEWING, COMPLETED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='교육 도입 문의';

-- 2. inquiry_courses 테이블 생성 (이미 존재하면 스킵)
CREATE TABLE IF NOT EXISTS inquiry_courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inquiry_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    FOREIGN KEY (inquiry_id) REFERENCES inquiries(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_inquiry_id (inquiry_id),
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='문의-코스 연결';

-- 완료 메시지
SELECT 'Migration completed successfully!' AS status;
