-- ========================================
-- tlawhdwn 회원 정보 조회 (운영 서버)
-- 데이터베이스: nallijaku_prod_db
-- ========================================

-- 데이터베이스 선택
USE nallijaku_prod_db;

-- 1. 기본 사용자 정보 ⭐ (가장 중요!)
SELECT 
    id,
    username,
    email,
    phone,
    organization,
    role,
    account_enabled,
    account_locked,
    email_verified,
    created_at,
    updated_at
FROM user
WHERE username = 'tlawhdwn';

-- 2. 강사 정보
SELECT 
    i.id AS instructor_id,
    i.user_id,
    i.name AS instructor_name,
    i.region,
    i.subtitle,
    i.image_url,
    i.profile_description,
    i.is_featured,
    i.created_at
FROM instructor i
JOIN user u ON i.user_id = u.id
WHERE u.username = 'tlawhdwn';

-- 3. 강의 그룹 목록
SELECT 
    icg.id AS group_id,
    icg.school_name,
    icg.student_count,
    icg.start_date,
    icg.end_date,
    icg.class_link,
    icg.announcement,
    icg.created_at,
    COUNT(icgc.id) AS course_count
FROM instructor_class_group icg
JOIN instructor i ON icg.instructor_id = i.id
JOIN user u ON i.user_id = u.id
LEFT JOIN instructor_class_group_course icgc ON icg.id = icgc.class_group_id
WHERE u.username = 'tlawhdwn'
GROUP BY icg.id
ORDER BY icg.created_at DESC;

-- 4. 강의 상세 목록
SELECT 
    icg.id AS group_id,
    icg.school_name,
    lm.id AS material_id,
    lm.title AS course_title,
    lm.description,
    c.name AS category_name
FROM instructor_class_group icg
JOIN instructor i ON icg.instructor_id = i.id
JOIN user u ON i.user_id = u.id
JOIN instructor_class_group_course icgc ON icg.id = icgc.class_group_id
JOIN learning_material lm ON icgc.learning_material_id = lm.id
LEFT JOIN category c ON lm.category_id = c.id
WHERE u.username = 'tlawhdwn'
ORDER BY icg.school_name, lm.title;

-- 5. 장바구니
SELECT 
    ci.id AS cart_item_id,
    lm.id AS material_id,
    lm.title,
    lm.price,
    c.name AS category_name,
    ci.added_at
FROM cart_item ci
JOIN user u ON ci.user_id = u.id
JOIN learning_material lm ON ci.learning_material_id = lm.id
LEFT JOIN category c ON lm.category_id = c.id
WHERE u.username = 'tlawhdwn'
ORDER BY ci.added_at DESC;

-- 6. 전체 요약 ⭐ (한눈에 보기)
SELECT 
    u.id AS user_id,
    u.username,
    u.email,
    u.phone,
    u.organization,
    u.role,
    u.account_enabled,
    u.account_locked,
    u.email_verified,
    u.created_at AS user_created_at,
    i.id AS instructor_id,
    i.name AS instructor_name,
    i.region AS instructor_region,
    i.is_featured,
    COUNT(DISTINCT icg.id) AS total_class_groups,
    COUNT(DISTINCT ci.id) AS cart_items_count
FROM user u
LEFT JOIN instructor i ON i.user_id = u.id
LEFT JOIN instructor_class_group icg ON icg.instructor_id = i.id
LEFT JOIN cart_item ci ON ci.user_id = u.id
WHERE u.username = 'tlawhdwn'
GROUP BY u.id, i.id;
