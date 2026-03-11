-- 강사 테이블에 계좌 정보 필드 추가
ALTER TABLE instructors 
ADD COLUMN bank_name VARCHAR(50) COMMENT '은행명',
ADD COLUMN account_number VARCHAR(50) COMMENT '계좌번호';