package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.Inquiry;
import com.nallijaku.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    
    /**
     * 특정 사용자의 문의 목록 조회
     */
    List<Inquiry> findByUserOrderByCreatedAtDesc(User user);
    
    /**
     * 모든 문의 목록 조회 (최신순)
     */
    List<Inquiry> findAllByOrderByCreatedAtDesc();
}
