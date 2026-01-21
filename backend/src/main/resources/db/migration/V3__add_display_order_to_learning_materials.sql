-- ========================================
-- V3: learning_materials 테이블에 display_order 컬럼 추가
-- 작성일: 2026-01-16
-- 설명: 드래그 앤 드롭으로 학습자료 순서 변경 기능 지원
-- ========================================

-- 1. display_order 컬럼 추가
ALTER TABLE learning_materials 
ADD COLUMN display_order INT NULL COMMENT '표시 순서 (드래그 앤 드롭용)';

-- 2. 인덱스 추가 (정렬 성능 향상)
CREATE INDEX idx_learning_materials_display_order 
ON learning_materials(display_order);

-- 3. 기존 데이터에 순서 부여 (생성일 기준)
-- MySQL 8.0+ 에서는 ROW_NUMBER() 사용 가능
SET @row_number = 0;
UPDATE learning_materials 
SET display_order = (@row_number:=@row_number + 1)
ORDER BY created_at ASC;
