-- 강의계획서 PDF 필드 추가
ALTER TABLE learning_materials 
ADD COLUMN syllabus_pdf VARCHAR(500) NULL COMMENT '강의계획서 PDF 파일 경로';
