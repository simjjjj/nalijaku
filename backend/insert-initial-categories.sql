-- ========================================
-- 초기 카테고리 데이터 삽입
-- (마이그레이션 후 서브카테고리 추가용)
-- ========================================

-- 메인 카테고리는 이미 마이그레이션 스크립트에서 생성됨
-- 여기서는 서브카테고리만 추가

-- 창업 서브카테고리
INSERT INTO categories (name, parent_id, display_order) VALUES
('배송', 2, 0),
('물류', 2, 1),
('마케팅', 2, 2);

-- 드론 서브카테고리
INSERT INTO categories (name, parent_id, display_order) VALUES
('기초', 3, 0),
('조종', 3, 1),
('촬영', 3, 2);

-- AI 서브카테고리
INSERT INTO categories (name, parent_id, display_order) VALUES
('머신러닝', 4, 0),
('딥러닝', 4, 1);

-- 환경 서브카테고리
INSERT INTO categories (name, parent_id, display_order) VALUES
('친환경', 5, 0),
('재생에너지', 5, 1);

-- 확인
SELECT 
    c.id,
    c.name,
    IFNULL(p.name, '메인 카테고리') as parent_name,
    c.display_order
FROM categories c
LEFT JOIN categories p ON c.parent_id = p.id
ORDER BY IFNULL(c.parent_id, 0), c.display_order;
