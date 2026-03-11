-- 문의-강좌 연결 테이블에 드론 교구 개수 추가
ALTER TABLE inquiry_courses
ADD COLUMN drone_quantity INT DEFAULT 0 COMMENT '드론 교구 개수';
