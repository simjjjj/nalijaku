-- 차시 테이블 생성
CREATE TABLE IF NOT EXISTS lessons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    lesson_order INT NOT NULL,
    materials TEXT NOT NULL,
    description TEXT NOT NULL,
    pdf_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_lesson_course_id (course_id),
    INDEX idx_lesson_order (lesson_order),
    UNIQUE KEY uk_course_lesson (course_id, lesson_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 드론 기초 자료 (courseId: 4) 차시 데이터
INSERT INTO lessons (course_id, lesson_order, materials, description, pdf_url) VALUES
(4, 1, '드론, 배터리, 충전기, 프로펠러', '드론의 기본 구조와 각 부품의 역할을 학습합니다. 드론의 주요 구성 요소와 안전한 취급 방법을 배웁니다.', '/lessons/drone-basics-lesson1.pdf'),
(4, 2, '드론, 조종기, 시뮬레이터', '드론의 기본 작동 원리와 양력 발생 메커니즘을 이해합니다. 드론이 어떻게 비행하는지 과학적으로 접근합니다.', '/lessons/drone-basics-lesson2.pdf'),
(4, 3, '드론, 조종기, 안전 장비', '드론 조종의 기초 기술을 배웁니다. 이착륙, 호버링, 기본 비행 조작을 실습합니다.', '/lessons/drone-basics-lesson3.pdf'),
(4, 4, '드론, 조종기, 안전 장비, 항공법 자료', '드론 운영 시 반드시 알아야 할 안전 수칙과 항공법 기초를 학습합니다. 책임감 있는 드론 조종자가 되기 위한 필수 지식입니다.', '/lessons/drone-basics-lesson4.pdf');
