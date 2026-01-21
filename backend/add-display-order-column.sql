-- ========================================
-- learning_materials 테이블에 display_order 컬럼 추가
-- 수동 배포용
-- ========================================

-- 1. display_order 컬럼 추가
ALTER TABLE learning_materials 
ADD COLUMN display_order INT NULL COMMENT '표시 순서 (드래그 앤 드롭용)';

-- 2. 인덱스 추가 (정렬 성능 향상)
CREATE INDEX idx_learning_materials_display_order 
ON learning_materials(display_order);

-- 3. 기존 데이터에 순서 부여 (생성일 기준)
SET @row_number = 0;
UPDATE learning_materials 
SET display_order = (@row_number:=@row_number + 1)
ORDER BY created_at ASC;

-- 4. 확인
SELECT id, title, display_order, created_at 
FROM learning_materials 
ORDER BY display_order;
