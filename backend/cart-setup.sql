-- 장바구니 테이블 생성
CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    learning_material_id BIGINT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_material (user_id, learning_material_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (learning_material_id) REFERENCES learning_materials(id) ON DELETE CASCADE
);

-- 인덱스 생성
CREATE INDEX idx_cart_user_id ON cart_items(user_id);
CREATE INDEX idx_cart_material_id ON cart_items(learning_material_id);
