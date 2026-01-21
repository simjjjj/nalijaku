-- Instructor 테이블의 JSON 컬럼을 TEXT로 변경
-- 기존 데이터 유지하면서 컬럼 타입 변경

USE nallijaku_prod_db;

-- JSON 컬럼을 TEXT로 변경
ALTER TABLE instructors 
    MODIFY COLUMN education TEXT,
    MODIFY COLUMN certificates TEXT,
    MODIFY COLUMN experience TEXT,
    MODIFY COLUMN awards TEXT;

-- 변경 확인
DESCRIBE instructors;
