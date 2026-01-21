package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    // 모든 카테고리 조회 (표시 순서대로)
    List<Category> findAllByOrderByDisplayOrderAsc();
    
    // 카테고리 이름으로 조회
    Optional<Category> findByName(String name);
}
