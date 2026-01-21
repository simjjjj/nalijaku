-- =====================================================
-- 날리자쿠 초기 스키마 (V1)
-- 생성일: 2026-01-15
-- 설명: JPA 엔티티 기반 전체 스키마
-- =====================================================

-- 1. 사용자 테이블
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(20) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(11) NOT NULL,
    organization VARCHAR(100) NOT NULL,
    role ENUM('STUDENT', 'TEACHER', 'INSTRUCTOR', 'GENERAL', 'ADMIN') NOT NULL,
    drone_experience BOOLEAN NOT NULL DEFAULT FALSE,
    terms_agreed BOOLEAN NOT NULL DEFAULT FALSE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    email_verification_token VARCHAR(255),
    account_locked BOOLEAN NOT NULL DEFAULT FALSE,
    account_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    last_login_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. 카테고리 테이블 (계층형)
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    parent_id BIGINT,
    display_order INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE CASCADE,
    INDEX idx_parent_id (parent_id),
    INDEX idx_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. 학습자료 테이블
CREATE TABLE IF NOT EXISTS learning_materials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT,
    image VARCHAR(255) NOT NULL,
    alt VARCHAR(100) NOT NULL,
    instructor VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    subtitle TEXT,
    description TEXT NOT NULL,
    price INT NOT NULL DEFAULT 0,
    duration VARCHAR(20) NOT NULL,
    level VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_category_id (category_id),
    INDEX idx_instructor (instructor),
    INDEX idx_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. 차시 테이블
CREATE TABLE IF NOT EXISTS lessons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    lesson_order INT NOT NULL,
    materials TEXT NOT NULL,
    description TEXT NOT NULL,
    pdf_url VARCHAR(500),
    type VARCHAR(20) DEFAULT '이론',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_course_id (course_id),
    INDEX idx_lesson_order (lesson_order),
    UNIQUE KEY unique_course_lesson (course_id, lesson_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. 강사 테이블
CREATE TABLE IF NOT EXISTS instructors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    region VARCHAR(20) NOT NULL,
    subtitle VARCHAR(200),
    image_url VARCHAR(500),
    profile_description TEXT,
    curriculum TEXT,
    education TEXT,
    certificates TEXT,
    experience TEXT,
    awards TEXT,
    is_featured BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_region (region),
    INDEX idx_is_featured (is_featured)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. 강사-강의 할당 테이블
CREATE TABLE IF NOT EXISTS instructor_courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    instructor_id BIGINT NOT NULL,
    learning_material_id BIGINT NOT NULL,
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (instructor_id) REFERENCES instructors(id) ON DELETE CASCADE,
    FOREIGN KEY (learning_material_id) REFERENCES learning_materials(id) ON DELETE CASCADE,
    UNIQUE KEY unique_instructor_course (instructor_id, learning_material_id),
    INDEX idx_instructor_id (instructor_id),
    INDEX idx_learning_material_id (learning_material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. 장바구니 테이블
CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    learning_material_id BIGINT NOT NULL,
    added_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (learning_material_id) REFERENCES learning_materials(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_material (user_id, learning_material_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. 교육 문의 테이블
CREATE TABLE IF NOT EXISTS education_inquiries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contact_person VARCHAR(50) NOT NULL,
    organization_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    grade VARCHAR(50),
    student_count VARCHAR(50),
    education_region VARCHAR(100),
    preferred_date VARCHAR(100),
    budget VARCHAR(50),
    selected_courses JSON,
    school_visit BOOLEAN NOT NULL DEFAULT FALSE,
    purchase_inquiry BOOLEAN NOT NULL DEFAULT FALSE,
    booth_entrustment BOOLEAN NOT NULL DEFAULT FALSE,
    career_experience BOOLEAN NOT NULL DEFAULT FALSE,
    other_inquiry BOOLEAN NOT NULL DEFAULT FALSE,
    other_text TEXT,
    message TEXT,
    additional_info TEXT,
    privacy_agreed BOOLEAN NOT NULL DEFAULT FALSE,
    marketing_agreed BOOLEAN NOT NULL DEFAULT FALSE,
    contact_agreed BOOLEAN NOT NULL DEFAULT FALSE,
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    assigned_admin VARCHAR(50),
    admin_notes TEXT,
    processed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. 파트너 신청 테이블
CREATE TABLE IF NOT EXISTS partner_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    applicant_name VARCHAR(50) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL,
    location VARCHAR(100),
    experience TEXT,
    class1cert BOOLEAN NOT NULL DEFAULT FALSE,
    class2cert BOOLEAN NOT NULL DEFAULT FALSE,
    class3cert BOOLEAN NOT NULL DEFAULT FALSE,
    instructor_cert BOOLEAN NOT NULL DEFAULT FALSE,
    practical_cert BOOLEAN NOT NULL DEFAULT FALSE,
    other_cert BOOLEAN NOT NULL DEFAULT FALSE,
    other_cert_text TEXT,
    privacy_agreed BOOLEAN NOT NULL DEFAULT FALSE,
    marketing_agreed BOOLEAN NOT NULL DEFAULT FALSE,
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    assigned_admin VARCHAR(50),
    admin_notes TEXT,
    interview_scheduled_at DATETIME,
    interview_notes TEXT,
    processed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
