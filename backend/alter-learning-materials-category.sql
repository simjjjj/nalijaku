-- 학습자료 카테고리 Enum 변경
-- 기존: String (자유 입력)
-- 변경: Enum (ALL, STARTUP, DRONE, AI, ENVIRONMENT)

-- 1. 기존 데이터 백업 (선택사항)
-- CREATE TABLE learning_materials_backup AS SELECT * FROM learning_materials;

-- 2. 카테고리 컬럼 타입 변경
ALTER TABLE learning_materials 
MODIFY COLUMN category VARCHAR(20) NOT NULL;

-- 3. 기존 데이터 업데이트 (필요한 경우)
-- 예시: 기존 "진로" -> "STARTUP"으로 변경
-- UPDATE learning_materials SET category = 'STARTUP' WHERE category = '진로';
-- UPDATE learning_materials SET category = 'DRONE' WHERE category = '드론';
-- UPDATE learning_materials SET category = 'AI' WHERE category = 'AI';
-- UPDATE learning_materials SET category = 'ENVIRONMENT' WHERE category = '환경';
-- UPDATE learning_materials SET category = 'ALL' WHERE category = '전체';

-- 4. 확인
SELECT DISTINCT category FROM learning_materials;
