-- Lesson 테이블에 type 컬럼 추가
-- 차시 유형: 이론, 실습, 게임

ALTER TABLE lessons 
ADD COLUMN type VARCHAR(20) DEFAULT '이론' AFTER pdf_url;

-- 기존 데이터에 기본값 설정
UPDATE lessons 
SET type = '이론' 
WHERE type IS NULL;

-- 확인
SELECT id, course_id, lesson_order, materials, description, type, pdf_url 
FROM lessons 
ORDER BY course_id, lesson_order;
