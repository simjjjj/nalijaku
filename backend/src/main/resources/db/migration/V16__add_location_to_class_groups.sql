-- 강의 그룹에 위치 정보 필드 추가
ALTER TABLE instructor_class_groups
ADD COLUMN location_name VARCHAR(255) COMMENT '위치명 (예: 서울초등학교 본관)',
ADD COLUMN latitude DOUBLE COMMENT '위도',
ADD COLUMN longitude DOUBLE COMMENT '경도',
ADD COLUMN address VARCHAR(500) COMMENT '주소';
