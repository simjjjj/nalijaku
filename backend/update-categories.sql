-- 기존 카테고리를 새로운 Enum 값으로 업데이트
USE nallijaku_prod_db;

-- 모든 기존 데이터를 DRONE으로 변경
UPDATE learning_materials SET category = 'DRONE';

-- 확인
SELECT id, category, title FROM learning_materials;
