-- ========================================
-- tlawhdwn 회원 정보 조회 (간단 버전)
-- MySQL Workbench에서 데이터베이스 선택 후 실행
-- ========================================

-- 먼저 현재 데이터베이스 확인
SELECT DATABASE();

-- 데이터베이스 목록 확인
SHOW DATABASES;

-- 테이블 목록 확인
SHOW TABLES;

-- ========================================
-- 아래 쿼리들은 데이터베이스를 명시하지 않음
-- MySQL Workbench에서 데이터베이스를 선택한 상태에서 실행
-- ========================================

-- 1. 기본 사용자 정보 (가장 간단)
SELECT * FROM user WHERE username = 'tlawhdwn';

-- 2. 강사 정보
SELECT 
    i.*
FROM instructor i
JOIN user u ON i.user_id = u.id
WHERE u.username = 'tlawhdwn';

-- 3. 강의 그룹 목록
SELECT 
    icg.id,
    icg.school_name,
    icg.student_count,
    icg.start_date,
    icg.end_date,
    icg.class_link,
    icg.announcement,
    COUNT(icgc.id) AS course_count
FROM instructor_class_group icg
JOIN instructor i ON icg.instructor_id = i.id
JOIN user u ON i.user_id = u.id
LEFT JOIN instructor_class_group_course icgc ON icg.id = icgc.class_group_id
WHERE u.username = 'tlawhdwn'
GROUP BY icg.id;

-- 4. 강의 상세 목록
SELECT 
    icg.school_name,
    lm.title AS course_title,
    lm.description,
    c.name AS category_name
FROM instructor_class_group icg
JOIN instructor i ON icg.instructor_id = i.id
JOIN user u ON i.user_id = u.id
JOIN instructor_class_group_course icgc ON icg.id = icgc.class_group_id
JOIN learning_material lm ON icgc.learning_material_id = lm.id
LEFT JOIN category c ON lm.category_id = c.id
WHERE u.username = 'tlawhdwn';

-- 5. 전체 요약
SELECT 
    u.id AS user_id,
    u.username,
    u.email,
    u.phone,
    u.organization,
    u.role,
    u.account_enabled,
    i.id AS instructor_id,
    i.name AS instructor_name,
    i.region,
    COUNT(DISTINCT icg.id) AS total_class_groups
FROM user u
LEFT JOIN instructor i ON i.user_id = u.id
LEFT JOIN instructor_class_group icg ON icg.instructor_id = i.id
WHERE u.username = 'tlawhdwn'
GROUP BY u.id, i.id;
