-- userId 13번에 강사 데이터 연결
-- 먼저 확인
SELECT * FROM instructors WHERE user_id = 13;

-- 결과가 없으면 기존 강사에 연결 (강사 ID 14번에 연결)
UPDATE instructors SET user_id = 13 WHERE id = 14;

-- 확인
SELECT * FROM instructors WHERE user_id = 13;
