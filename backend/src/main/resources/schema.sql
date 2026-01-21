-- ================================
-- 날리자쿠 드론 교육 플랫폼 데이터베이스 스키마 (최적화 버전)
-- ================================

-- 데이터베이스 생성
DROP DATABASE IF EXISTS nallijaku_db;
CREATE DATABASE nallijaku_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- DB 사용자 생성 및 권한 부여
CREATE USER IF NOT EXISTS 'nallijaku_user'@'localhost' IDENTIFIED BY 'password123';
GRANT ALL PRIVILEGES ON nallijaku_db.* TO 'nallijaku_user'@'localhost';
FLUSH PRIVILEGES;

-- DB 선택
USE nallijaku_db;

-- ================================
-- 사용자 테이블
-- ================================
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(20) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE,
    organization VARCHAR(100) NOT NULL, -- 소속 기관 (affiliation)
    role VARCHAR(20) NOT NULL, -- 직무/역할
    phone VARCHAR(15) NOT NULL,
    drone_experience TINYINT(1) DEFAULT 0, -- 드론 강의 경험 (0=없음, 1=있음)
    terms_agreed TINYINT(1) NOT NULL DEFAULT 0,
    email_verified TINYINT(1) NOT NULL DEFAULT 0,
    email_verification_token VARCHAR(255),
    account_locked TINYINT(1) NOT NULL DEFAULT 0,
    account_enabled TINYINT(1) NOT NULL DEFAULT 1,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_role CHECK (role IN ('STUDENT', 'TEACHER', 'INSTRUCTOR', 'GENERAL', 'ADMIN')),

    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_organization (organization),
    INDEX idx_phone (phone),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 리프레시 토큰 테이블
-- ================================
CREATE TABLE refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_refresh_token (token),
    INDEX idx_refresh_user_id (user_id),
    INDEX idx_refresh_expiry (expiry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 이메일 인증 로그 테이블
-- ================================
CREATE TABLE email_verification_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    email VARCHAR(100) NOT NULL,
    verification_token VARCHAR(255) NOT NULL,
    verified_at TIMESTAMP NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_ev_user_id (user_id),
    INDEX idx_ev_token (verification_token),
    INDEX idx_ev_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 로그인 시도 로그 테이블
-- ================================
CREATE TABLE login_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(20) NOT NULL,
    ip_address VARCHAR(45) NOT NULL,
    success TINYINT(1) NOT NULL DEFAULT 0,
    failure_reason VARCHAR(100),
    attempted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_la_username (username),
    INDEX idx_la_ip_address (ip_address),
    INDEX idx_la_attempted_at (attempted_at),
    INDEX idx_la_success (success)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 사용자 활동 로그 테이블
-- ================================
CREATE TABLE user_activity_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    activity_type VARCHAR(50) NOT NULL, -- LOGIN, LOGOUT, REGISTER 등
    ip_address VARCHAR(45) NOT NULL,
    user_agent TEXT,
    details JSON,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_ua_user_id (user_id),
    INDEX idx_ua_activity_type (activity_type),
    INDEX idx_ua_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 초기 관리자 계정
-- ================================
INSERT IGNORE INTO users (username, password, email, organization, role, phone, terms_agreed, email_verified, account_enabled) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM1JJ5z/S1p7DQTP9lNu', 
        'admin@nallijaku.com', '날리자쿠', 'ADMIN', '01012345678', 1, 1, 1);

-- ================================
-- 교육 도입문의 테이블
-- ================================
CREATE TABLE education_inquiries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organization_name VARCHAR(100) NOT NULL, -- schoolName
    contact_person VARCHAR(50) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    student_count VARCHAR(50), -- 학생 수 (선택)
    grade VARCHAR(50), -- 학년 (선택)
    preferred_date VARCHAR(100), -- 희망 일정 (선택)
    message TEXT, -- 추가 메시지 (선택)
    -- 상담 내용 체크박스들
    purchase_inquiry TINYINT(1) DEFAULT 0, -- 교구 구매 문의
    school_visit TINYINT(1) DEFAULT 0, -- 학교(기관) 출강 문의
    career_experience TINYINT(1) DEFAULT 0, -- 진로 체험 출강 문의
    booth_entrustment TINYINT(1) DEFAULT 0, -- 체험 부스 위탁 문의
    other_inquiry TINYINT(1) DEFAULT 0, -- 기타
    other_text TEXT, -- 기타 내용
    -- 동의 사항
    contact_agreed TINYINT(1) NOT NULL DEFAULT 0, -- 연락 동의 (묵시적)
    privacy_agreed TINYINT(1) NOT NULL DEFAULT 0, -- 개인정보 동의
    marketing_agreed TINYINT(1) NOT NULL DEFAULT 0, -- 마케팅 동의 (기본 false)
    -- 관리자용
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    assigned_admin VARCHAR(50),
    admin_notes TEXT,
    processed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_inquiry_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),

    INDEX idx_ei_organization_name (organization_name),
    INDEX idx_ei_contact_person (contact_person),
    INDEX idx_ei_phone_number (phone_number),
    INDEX idx_ei_email (email),
    INDEX idx_ei_status (status),
    INDEX idx_ei_assigned_admin (assigned_admin),
    INDEX idx_ei_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 파트너 지원 테이블
-- ================================
CREATE TABLE partner_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    applicant_name VARCHAR(50) NOT NULL, -- contactPerson (이름)
    phone_number VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL,
    location VARCHAR(100), -- 활동지역
    experience TEXT, -- 경력 사항
    -- 드론 자격증 종류
    practical_cert TINYINT(1) DEFAULT 0, -- 실기평가조종 자격증
    class1_cert TINYINT(1) DEFAULT 0, -- 1종 조종 자격증
    class2_cert TINYINT(1) DEFAULT 0, -- 2종 조종 자격증
    class3_cert TINYINT(1) DEFAULT 0, -- 3종 조종 자격증
    instructor_cert TINYINT(1) DEFAULT 0, -- 교관 자격증
    other_cert TINYINT(1) DEFAULT 0, -- 기타
    other_cert_text TEXT, -- 기타 내용
    -- 동의 사항
    privacy_agreed TINYINT(1) NOT NULL DEFAULT 0,
    marketing_agreed TINYINT(1) NOT NULL DEFAULT 0,
    -- 관리자용
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    assigned_admin VARCHAR(50),
    admin_notes TEXT,
    processed_at TIMESTAMP NULL,
    interview_scheduled_at TIMESTAMP NULL,
    interview_notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_partner_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),

    INDEX idx_pa_applicant_name (applicant_name),
    INDEX idx_pa_phone_number (phone_number),
    INDEX idx_pa_email (email),
    INDEX idx_pa_location (location),
    INDEX idx_pa_status (status),
    INDEX idx_pa_assigned_admin (assigned_admin),
    INDEX idx_pa_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 관리자 알림 테이블
-- ================================
CREATE TABLE admin_notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    notification_type VARCHAR(30) NOT NULL,
    reference_id BIGINT,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    admin_username VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP NULL,

    CONSTRAINT chk_notification_type CHECK (notification_type IN ('EDUCATION_INQUIRY', 'PARTNER_APPLICATION', 'USER_REGISTRATION', 'SYSTEM')),

    INDEX idx_an_type (notification_type),
    INDEX idx_an_reference_id (reference_id),
    INDEX idx_an_is_read (is_read),
    INDEX idx_an_admin_username (admin_username),
    INDEX idx_an_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 학습자료 테이블
-- ================================
CREATE TABLE learning_materials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(50) NOT NULL,
    image VARCHAR(255) NOT NULL,
    alt VARCHAR(100) NOT NULL,
    instructor VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    subtitle TEXT,
    description TEXT NOT NULL,
    price INT NOT NULL DEFAULT 0,
    duration VARCHAR(20) NOT NULL,
    level VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_level CHECK (level IN ('초급', '중급', '고급')),

    INDEX idx_lm_category (category),
    INDEX idx_lm_instructor (instructor),
    INDEX idx_lm_level (level),
    INDEX idx_lm_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 학습자료 초기 데이터 (12개)
-- ================================
INSERT INTO learning_materials (category, image, alt, instructor, title, subtitle, description, price, duration, level) VALUES
('진로', '/학습자료/진로-배송.png', '진로-배송', '유한상 강사', '진로-배송', '24년 2학기 디지털 새싹 데이터 분석가 전용 커리큘럼', '배송 드론의 개념과 실제 운영 방식을 배우는 커리큘럼입니다.', 0, '2시간', '초급'),
('항공법', '/학습자료/항공법 atoz.png', '항공법 A to Z', '하가연 강사', '항공법 A to Z', '자격증 시험에 나오는 기본적인 항공법 지식', '드론 조종자가 반드시 알아야 할 항공법의 기초부터 심화까지 다룹니다.', 0, '3시간', '중급'),
('군 드론', '/학습자료/군드론.png', '군 드론', '하가연 강사', '군드론', '최초 드론은 세계1차대전부터 이용되었습니다. 생각보다 오래전에 쓰인 기술, 과거에는 어떤 모습이었을까요?', '군사용 드론의 역사와 현재의 기술 발전을 살펴봅니다.', 0, '2.5시간', '중급'),
('드론 기초', '/학습자료/드론기초자료.png', '드론 기초자료', '유한상 강사', '드론 기초 자료', '드론을 처음 접하는 사람들을 위한 자료', '드론의 기본 구조, 작동 원리, 안전 수칙을 배우는 입문 과정입니다.', 0, '1.5시간', '초급'),
('진로', '/학습자료/진로-방제.png', '진로-방제', '임승원 강사', '진로-방제', '드론 산업분야에서 가장 성공한 드론 방제', '농업용 방제 드론의 원리와 실제 운영 사례를 학습합니다.', 0, '2시간', '중급'),
('진로', '/학습자료/진로-촬영.png', '진로-촬영', '하가연 강사', '진로-촬영', '영화촬영시, 핑수적으로 넣는 항공촬영샷', '영상 제작에 필요한 드론 촬영 기법과 편집 방법을 배웁니다.', 0, '3시간', '중급'),
('항공 역학', '/학습자료/항공역학.png', '항공역학', '유한상 강사', '양력의 원리를 쉽게 배우는 교육자료', '드론의 기초 작동 원리와 관련 개념을 이해하고 직접 드론을 제작하여 비행하는 실습으로 구성된 커리큘럼입니다.', '항공 역학의 기본 원리부터 드론 비행 원리까지 과학적으로 접근합니다.', 0, '2.5시간', '중급'),
('드론 조종', '/학습자료/드론 조종.png', '드론 조종', '유한상 강사', '드론 조종법 고급편', '드론 조종법은 알지만 아직 조종이 미숙한 사람들을 위한 교육', '기본 조종을 넘어 고급 비행 기술과 안전한 운영 방법을 배웁니다.', 0, '2시간', '고급'),
('진로', '/학습자료/진로-소방.png', '진로-소방', '임승원 강사', '진로-소방', '산불, 안전 초기진압이 가능한 소방드론', '소방 분야에서 활용되는 드론의 역할과 운영 방식을 학습합니다.', 0, '2시간', '중급'),
('진로', '/학습자료/진로-스포츠.png', '진로-스포츠', '하가연 강사', '진로-스포츠', '축구드론, 레이싱드론 등 새로운 드론형태를 찾아보자', '스포츠 분야의 새로운 드론 활용 사례와 미래 가능성을 탐색합니다.', 0, '2시간', '초급'),
('진로', '/학습자료/진로-시설.png', '진로-시설', '유한상 강사', '진로-시설점검드론', '사람이 직접 확인하기 어려운 곳을 드론으로 점검', '건설, 인프라 점검 등 산업용 드론의 활용 방법을 배웁니다.', 0, '2.5시간', '중급'),
('항공촬영기법', '/학습자료/항공촬영.png', '항공촬영', '유한상 강사', '항공 촬영 기법', '패닝샷, 트레킹, 버드아이뷰 등 다양한 촬영기법 활용', '전문적인 항공 촬영 기법과 영상미를 높이는 방법을 학습합니다.', 0, '3시간', '고급');

-- ================================
-- 강사 테이블
-- ================================
CREATE TABLE instructors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    region VARCHAR(20) NOT NULL,
    subtitle VARCHAR(200),
    image_url VARCHAR(500),
    profile_description TEXT,
    curriculum TEXT,
    is_featured BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_inst_name (name),
    INDEX idx_inst_region (region),
    INDEX idx_inst_is_featured (is_featured)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ================================
-- 강사 초기 데이터 (4명)
-- ================================
INSERT INTO instructors (name, region, subtitle, image_url, is_featured) VALUES
('이동연', '수원', '코딩으로 배우는 드론', '/강사소개/dongyeon.jpeg', false),
('유한상', '충북', '대한드론협회 주강사 출신', '/강사소개/hansang.png', false),
('임승원', '서울', '드론으로 세상을 열다', '/강사소개/seungwon.png', false),
('이민상', '경남', '드론운용병 출신 강사', '/강사소개/minsang.png', true);

-- ================================
-- 테스트용 사용자 계정
-- ================================
INSERT IGNORE INTO users (username, password, email, organization, role, phone, terms_agreed, email_verified, account_enabled) 
VALUES 
    ('student1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM1JJ5z/S1p7DQTP9lNu', 'student1@test.com', '충주대학교', 'STUDENT', '01011111111', 1, 1, 1),
    ('teacher1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM1JJ5z/S1p7DQTP9lNu', 'teacher1@test.com', '충주중학교', 'TEACHER', '01022222222', 1, 1, 1),
    ('instructor1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM1JJ5z/S1p7DQTP9lNu', 'instructor1@test.com', '드론교육원', 'INSTRUCTOR', '01033333333', 1, 1, 1);