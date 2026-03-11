-- 출근 관리 테이블 생성
CREATE TABLE attendances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    instructor_id BIGINT NOT NULL,
    course_group_id BIGINT NOT NULL,
    check_in_time TIMESTAMP NOT NULL,
    check_out_time TIMESTAMP NULL,
    latitude DECIMAL(10, 8) NULL COMMENT '위도',
    longitude DECIMAL(11, 8) NULL COMMENT '경도',
    status ENUM('CHECKED_IN', 'PENDING', 'COMPLETED') NOT NULL DEFAULT 'CHECKED_IN' COMMENT '출근 상태',
    payment INT NULL COMMENT '지급 금액',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_instructor_id (instructor_id),
    INDEX idx_course_group_id (course_group_id),
    INDEX idx_check_in_time (check_in_time)
);

-- 정산 관리 테이블 생성
CREATE TABLE settlements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    instructor_id BIGINT NOT NULL,
    year INT NOT NULL,
    month INT NOT NULL,
    total_amount INT NOT NULL DEFAULT 0 COMMENT '총 정산 금액',
    status ENUM('PENDING', 'CONFIRMED', 'COMPLETED') NOT NULL DEFAULT 'PENDING' COMMENT '정산 상태',
    paid_at TIMESTAMP NULL COMMENT '지급 일시',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_instructor_year_month (instructor_id, year, month),
    INDEX idx_instructor_id (instructor_id),
    INDEX idx_year_month (year, month)
);