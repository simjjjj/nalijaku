-- ========================================
-- 계층형 카테고리 시스템 마이그레이션 스크립트
-- ========================================

-- Step 1: 백업 테이블 생성
CREATE TABLE IF NOT EXISTS learning_materials_backup AS 
SELECT * FROM learning_materials;

-- Step 2: categories 테이블 생성
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    parent_id BIGINT NULL,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE CASCADE,
    INDEX idx_parent_id (parent_id),
    INDEX idx_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Step 3: 기존 ENUM 카테고리를 categories 테이블에 삽입
INSERT INTO categories (name, parent_id, display_order) VALUES
('전체', NULL, 0),
('창업', NULL, 1),
('드론', NULL, 2),
('AI', NULL, 3),
('환경', NULL, 4);

-- Step 4: learning_materials에 category_id 컬럼 추가
ALTER TABLE learning_materials 
ADD COLUMN category_id BIGINT NULL AFTER category;

-- Step 5: ENUM 값을 category_id로 매핑
UPDATE learning_materials SET category_id = 
    CASE category
        WHEN 'ALL' THEN 1
        WHEN 'STARTUP' THEN 2
        WHEN 'DRONE' THEN 3
        WHEN 'AI' THEN 4
        WHEN 'ENVIRONMENT' THEN 5
    END;

-- Step 6: 기존 category 컬럼 삭제
ALTER TABLE learning_materials 
DROP COLUMN category;

-- Step 7: FK 제약조건 추가
ALTER TABLE learning_materials 
ADD CONSTRAINT fk_learning_materials_category 
FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL;

-- Step 8: 인덱스 추가
ALTER TABLE learning_materials 
ADD INDEX idx_category_id (category_id);

-- ========================================
-- 검증 쿼리
-- ========================================

-- 카테고리 목록 확인
SELECT * FROM categories ORDER BY parent_id, display_order;

-- 학습자료와 카테고리 조인 확인
SELECT 
    lm.id,
    lm.title,
    c.name as category_name,
    p.name as parent_category_name
FROM learning_materials lm
LEFT JOIN categories c ON lm.category_id = c.id
LEFT JOIN categories p ON c.parent_id = p.id
LIMIT 10;

-- ========================================
-- 롤백 스크립트 (문제 발생 시 사용)
-- ========================================

/*
-- 1. learning_materials 복원
DROP TABLE learning_materials;
CREATE TABLE learning_materials AS SELECT * FROM learning_materials_backup;

-- 2. categories 테이블 삭제
DROP TABLE categories;

-- 3. 백업 테이블 삭제
DROP TABLE learning_materials_backup;
*/
