-- 강사 테이블에 시급 컬럼 추가
-- hourly_rate: 시간당 강의료 (원 단위)

ALTER TABLE instructors 
ADD COLUMN hourly_rate INT DEFAULT 0 COMMENT '시간당 강의료 (원)';
