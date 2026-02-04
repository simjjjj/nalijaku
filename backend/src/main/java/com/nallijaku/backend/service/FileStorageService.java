package com.nallijaku.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    /**
     * 파일 저장
     */
    public String storeFile(MultipartFile file, String subDirectory) {
        try {
            // 파일명 정리
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            
            // 파일명 검증
            if (originalFilename.contains("..")) {
                throw new RuntimeException("파일명에 부적절한 경로가 포함되어 있습니다: " + originalFilename);
            }
            
            // 고유한 파일명 생성 (중복 방지)
            String fileExtension = "";
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex > 0) {
                fileExtension = originalFilename.substring(dotIndex);
            }
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
            
            // 저장 경로 생성
            Path uploadPath = Paths.get(uploadDir, subDirectory);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // 파일 저장
            Path targetLocation = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            
            // 저장된 파일의 상대 경로 반환
            return "/" + subDirectory + "/" + uniqueFilename;
            
        } catch (IOException ex) {
            throw new RuntimeException("파일 저장 중 오류가 발생했습니다: " + file.getOriginalFilename(), ex);
        }
    }

    /**
     * 학습자료 이미지 저장 (전용 메서드)
     */
    public String storeLearningMaterialImage(MultipartFile file) {
        return storeFile(file, "학습자료");
    }
    
    /**
     * 강의계획서 PDF 저장
     */
    public String storeSyllabusPdf(MultipartFile file) {
        // PDF 파일 검증
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new RuntimeException("PDF 파일만 업로드 가능합니다.");
        }
        
        // 파일 크기 검증 (100MB)
        if (file.getSize() > 100 * 1024 * 1024) {
            throw new RuntimeException("파일 크기는 100MB를 초과할 수 없습니다.");
        }
        
        return storeFile(file, "syllabuses");
    }

    /**
     * 파일 삭제
     */
    public void deleteFile(String filePath) {
        try {
            Path path = Paths.get(uploadDir + filePath);
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            throw new RuntimeException("파일 삭제 중 오류가 발생했습니다: " + filePath, ex);
        }
    }

    /**
     * 파일 존재 여부 확인
     */
    public boolean fileExists(String filePath) {
        Path path = Paths.get(uploadDir + filePath);
        return Files.exists(path);
    }
}
