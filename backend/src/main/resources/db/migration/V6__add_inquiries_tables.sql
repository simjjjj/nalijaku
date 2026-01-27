-- 교육 도입 문의 테이블 생성
CREATE TABLE IF NOT EXISTS inquiries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    organization_name VARCHAR(100) NOT NULL COMMENT '기관명',
    contact_person VARCHAR(50) NOT NULL COMMENT '담당자명',
    phone VARCHAR(15) NOT NULL COMMENT '연락처',
    email VARCHAR(100) COMMENT '이메일',
    student_count VARCHAR(50) COMMENT '학생 수',
    preferred_date VARCHAR(100) COMMENT '희망 일정',
    message TEXT COMMENT '문의 내용',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '상태: PENDING, REVIEWING, COMPLETED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='교육 도입 문의';

-- 문의-코스 연결 테이블 생성
CREATE TABLE IF NOT EXISTS inquiry_courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inquiry_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    FOREIGN KEY (inquiry_id) REFERENCES inquiries(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_inquiry_id (inquiry_id),
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='문의-코스 연결';
