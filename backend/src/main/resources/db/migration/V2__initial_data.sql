-- =====================================================
-- 날리자쿠 초기 데이터 (V2)
-- 생성일: 2026-01-15
-- 설명: 기본 카테고리, 관리자 계정 등
-- =====================================================

-- 1. 관리자 계정 생성
-- 비밀번호: admin123 (BCrypt 해시)
INSERT INTO users (username, password, email, phone, organization, role, drone_experience, terms_agreed, email_verified, account_enabled, created_at)
SELECT 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@nallijaku.com', '01012345678', '날리자쿠', 'ADMIN', FALSE, TRUE, TRUE, TRUE, NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

-- 2. 카테고리 초기 데이터
-- 메인 카테고리
INSERT INTO categories (name, parent_id, display_order) VALUES
('전체', NULL, 0),
('창업', NULL, 1),
('드론', NULL, 2),
('AI', NULL, 3),
('환경', NULL, 4)
ON DUPLICATE KEY UPDATE name=name;

-- 창업 서브카테고리
SET @startup_id = (SELECT id FROM categories WHERE name = '창업' AND parent_id IS NULL);
INSERT INTO categories (name, parent_id, display_order) VALUES
('배송', @startup_id, 0),
('물류', @startup_id, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 드론 서브카테고리
SET @drone_id = (SELECT id FROM categories WHERE name = '드론' AND parent_id IS NULL);
INSERT INTO categories (name, parent_id, display_order) VALUES
('기초', @drone_id, 0),
('조종', @drone_id, 1),
('촬영', @drone_id, 2)
ON DUPLICATE KEY UPDATE name=name;

-- AI 서브카테고리
SET @ai_id = (SELECT id FROM categories WHERE name = 'AI' AND parent_id IS NULL);
INSERT INTO categories (name, parent_id, display_order) VALUES
('머신러닝', @ai_id, 0),
('딥러닝', @ai_id, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 환경 서브카테고리
SET @env_id = (SELECT id FROM categories WHERE name = '환경' AND parent_id IS NULL);
INSERT INTO categories (name, parent_id, display_order) VALUES
('친환경', @env_id, 0),
('재생에너지', @env_id, 1)
ON DUPLICATE KEY UPDATE name=name;

-- 3. 강사 초기 데이터
INSERT INTO instructors (name, region, subtitle, image_url, is_featured, created_at) 
SELECT '이동연', '수원', '코딩으로 배우는 드론', '/강사소개/dongyeon.jpeg', FALSE, NOW()
WHERE NOT EXISTS (SELECT 1 FROM instructors WHERE name = '이동연' AND region = '수원');

INSERT INTO instructors (name, region, subtitle, image_url, is_featured, created_at) 
SELECT '유한상', '충북', '대한드론협회 주강사 출신', '/강사소개/hansang.png', FALSE, NOW()
WHERE NOT EXISTS (SELECT 1 FROM instructors WHERE name = '유한상' AND region = '충북');

INSERT INTO instructors (name, region, subtitle, image_url, is_featured, created_at) 
SELECT '임승원', '서울', '드론으로 세상을 열다', '/강사소개/seungwon.png', FALSE, NOW()
WHERE NOT EXISTS (SELECT 1 FROM instructors WHERE name = '임승원' AND region = '서울');

INSERT INTO instructors (name, region, subtitle, image_url, is_featured, created_at) 
SELECT '이민상', '경남', '드론운용병 출신 강사', '/강사소개/minsang.png', TRUE, NOW()
WHERE NOT EXISTS (SELECT 1 FROM instructors WHERE name = '이민상' AND region = '경남');
