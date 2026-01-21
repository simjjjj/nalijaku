package com.nallijaku.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 업로드된 파일을 정적 리소스로 서빙
        File uploadPath = new File(uploadDir);
        String absolutePath = uploadPath.getAbsolutePath();
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + absolutePath + "/");
        
        // 학습자료 이미지 전용 경로
        registry.addResourceHandler("/학습자료/**")
                .addResourceLocations("file:" + absolutePath + "/학습자료/");
        
        // 강사소개 이미지 전용 경로
        registry.addResourceHandler("/강사소개/**")
                .addResourceLocations("file:" + absolutePath + "/강사소개/");
        
        // 차시 PDF 파일 전용 경로
        registry.addResourceHandler("/lessons/**")
                .addResourceLocations("file:" + absolutePath + "/lessons/");
    }
}
