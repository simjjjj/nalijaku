-- 문의-강좌 연결 테이블에 세부 정보 추가
ALTER TABLE inquiry_courses
ADD COLUMN selected_modules TEXT COMMENT '선택된 모듈 ID 배열 (JSON)',
ADD COLUMN drone_option VARCHAR(20) DEFAULT 'none' COMMENT '드론 교구 옵션: none, purchase, rental';
