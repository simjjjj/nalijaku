-- Push 구독 정보 테이블 생성
CREATE TABLE push_subscriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    subscription TEXT NOT NULL COMMENT 'JSON 형태의 구독 정보',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
);

-- 알림 설정 테이블 생성
CREATE TABLE notification_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '알림 활성화 여부',
    lecture_reminder BOOLEAN NOT NULL DEFAULT TRUE COMMENT '수업 알림 여부',
    lecture_reminder_time INT NOT NULL DEFAULT 10 COMMENT '수업 알림 시간 (분)',
    settlement_notification BOOLEAN NOT NULL DEFAULT TRUE COMMENT '정산 알림 여부',
    notice_notification BOOLEAN NOT NULL DEFAULT TRUE COMMENT '공지사항 알림 여부',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
);