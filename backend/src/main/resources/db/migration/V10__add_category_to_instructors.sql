-- 강사 테이블에 category 컬럼 추가
-- category: 강사의 전문 분야 (AI, 창업, 드론, 환경)

ALTER TABLE instructors 
ADD COLUMN category VARCHAR(50) COMMENT '강사 전문 분야 (AI, 창업, 드론, 환경)';

-- 기존 데이터에 기본값 설정 (선택사항)
-- UPDATE instructors SET category = '드론' WHERE category IS NULL;
