-- 강의 그룹 테이블에 요일 및 시간 정보 추가
-- day_of_week: 강의 요일 배열 (JSON 형태로 저장)
-- start_time: 강의 시작 시간
-- end_time: 강의 종료 시간

ALTER TABLE instructor_class_groups 
ADD COLUMN day_of_week JSON COMMENT '강의 요일 배열 (예: ["월", "수", "금"])',
ADD COLUMN start_time TIME COMMENT '강의 시작 시간 (예: 14:00:00)',
ADD COLUMN end_time TIME COMMENT '강의 종료 시간 (예: 16:00:00)';
