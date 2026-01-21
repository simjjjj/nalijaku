-- ========================================
-- V5: categories 테이블 계층 구조 제거
-- 작성일: 2026-01-21
-- 설명: 서브카테고리 제거, 평면 구조로 변경
-- ========================================

-- 1. 외래키 제약조건 제거
ALTER TABLE categories DROP FOREIGN KEY IF EXISTS categories_ibfk_1;

-- 2. parent_id 컬럼 제거
ALTER TABLE categories DROP COLUMN IF EXISTS parent_id;

-- 3. 서브카테고리 데이터 삭제 (메인 카테고리만 유지)
DELETE FROM categories WHERE name IN ('배송', '물류', '기초', '조종', '촬영', '머신러닝', '딥러닝', '친환경', '재생에너지');

-- 4. 메인 카테고리만 남김 (전체, 창업, 드론, AI, 환경)
-- 이미 존재하는 데이터는 유지됨
