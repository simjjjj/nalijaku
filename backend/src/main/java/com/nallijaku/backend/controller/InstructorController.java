package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.BankInfoUpdateRequest;
import com.nallijaku.backend.dto.InstructorCreateRequest;
import com.nallijaku.backend.dto.InstructorDetailResponse;
import com.nallijaku.backend.dto.InstructorResponse;
import com.nallijaku.backend.dto.InstructorCourseResponse;
import com.nallijaku.backend.dto.LearningMaterialResponse;
import com.nallijaku.backend.entity.Instructor;
import com.nallijaku.backend.entity.InstructorCourse;
import com.nallijaku.backend.entity.LearningMaterial;
import com.nallijaku.backend.repository.InstructorRepository;
import com.nallijaku.backend.repository.InstructorCourseRepository;
import com.nallijaku.backend.repository.LearningMaterialRepository;
import com.nallijaku.backend.service.InstructorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.HashMap;

/**
 * 강사 컨트롤러
 */
@RestController
@RequestMapping("/instructors")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class InstructorController {
    
    @Autowired
    private InstructorService instructorService;
    
    @Autowired
    private InstructorRepository instructorRepository;
    
    @Autowired
    private InstructorCourseRepository instructorCourseRepository;
    
    @Autowired
    private LearningMaterialRepository learningMaterialRepository;
    
    @Autowired
    private com.nallijaku.backend.repository.InstructorClassGroupRepository instructorClassGroupRepository;
    
    @Autowired
    private com.nallijaku.backend.service.LessonService lessonService;
    
    /**
     * 전체 또는 지역별 강사 목록 조회 (상세 정보 포함)
     * GET /api/instructors
     * GET /api/instructors?region=서울
     */
    @GetMapping
    public ResponseEntity<List<InstructorDetailResponse>> getInstructors(
            @RequestParam(required = false) String region) {
        List<InstructorDetailResponse> instructors = instructorService.getInstructorsWithDetail(region);
        return ResponseEntity.ok(instructors);
    }
    
    /**
     * Featured 강사 조회 (배너용)
     * GET /api/instructors/featured
     */
    @GetMapping("/featured")
    public ResponseEntity<InstructorResponse> getFeaturedInstructor() {
        InstructorResponse instructor = instructorService.getFeaturedInstructor();
        if (instructor == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(instructor);
    }
    
    /**
     * 강사 상세 정보 조회
     * GET /api/instructors/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<InstructorDetailResponse> getInstructorDetail(@PathVariable Long id) {
        InstructorDetailResponse instructor = instructorService.getInstructorDetail(id);
        return ResponseEntity.ok(instructor);
    }
    
    /**
     * userId로 강사 정보 조회 (출근부 앱용)
     * GET /api/instructors/by-user/{userId}
     */
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ApiResponse<InstructorDetailResponse>> getInstructorByUserId(@PathVariable Long userId) {
        InstructorDetailResponse response = instructorService.getInstructorByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("강사 정보 조회 성공", response));
    }
    
    /**
     * userId로 강사의 강의 목록 조회
     * GET /api/instructors/by-user/{userId}/courses
     */
    @GetMapping("/by-user/{userId}/courses")
    public ResponseEntity<ApiResponse<List<com.nallijaku.backend.dto.ClassGroupResponse>>> getCoursesByUserId(
            @PathVariable Long userId) {
        
        // userId로 instructor 찾기
        Instructor instructor = instructorRepository.findByUserId(userId)
                .orElse(null);
        
        // instructor가 없으면 빈 배열 반환 (강사 소개 페이지에 등록되지 않은 경우)
        if (instructor == null) {
            return ResponseEntity.ok(
                ApiResponse.success("강의 목록 조회 성공 (강사 정보 없음)", new java.util.ArrayList<>())
            );
        }
        
        // 해당 instructor의 강의 그룹 목록 조회
        List<com.nallijaku.backend.entity.InstructorClassGroup> classGroups = 
            instructorClassGroupRepository.findByInstructorIdWithCourses(instructor.getId());
        
        // 각 강의 그룹의 학습자료에 차시 정보 로드 (선택된 차시만 필터링)
        classGroups.forEach(classGroup -> {
            classGroup.getCourses().forEach(course -> {
                com.nallijaku.backend.entity.LearningMaterial material = course.getLearningMaterial();
                
                // 모든 차시 로드
                List<com.nallijaku.backend.dto.LessonResponse> allLessons = 
                    lessonService.getLessonsByCourseId(material.getId());
                
                // selectedLessons가 있으면 필터링, 없으면 전체 반환
                String selectedLessonsJson = course.getSelectedLessons();
                if (selectedLessonsJson != null && !selectedLessonsJson.trim().isEmpty()) {
                    try {
                        // JSON 파싱: "[13,15,20]" -> List<Long>
                        com.fasterxml.jackson.databind.ObjectMapper mapper = 
                            new com.fasterxml.jackson.databind.ObjectMapper();
                        List<Long> selectedIds = mapper.readValue(
                            selectedLessonsJson, 
                            new com.fasterxml.jackson.core.type.TypeReference<List<Long>>() {}
                        );
                        
                        // 선택된 차시만 필터링
                        List<com.nallijaku.backend.dto.LessonResponse> filteredLessons = allLessons.stream()
                            .filter(lesson -> selectedIds.contains(lesson.getId()))
                            .collect(Collectors.toList());
                        
                        material.setLessons(filteredLessons);
                    } catch (Exception e) {
                        // JSON 파싱 실패 시 전체 차시 반환
                        System.err.println("selectedLessons JSON 파싱 실패: " + e.getMessage());
                        material.setLessons(allLessons);
                    }
                } else {
                    // selectedLessons가 없으면 전체 차시 반환
                    material.setLessons(allLessons);
                }
            });
        });
        
        List<com.nallijaku.backend.dto.ClassGroupResponse> responses = classGroups.stream()
                .map(com.nallijaku.backend.dto.ClassGroupResponse::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(
            ApiResponse.success("강의 목록 조회 성공", responses)
        );
    }
    
    /**
     * 강사 등록 (이미지 포함)
     * POST /api/instructors
     */
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<InstructorDetailResponse>> createInstructor(
            @Valid @ModelAttribute InstructorCreateRequest request,
            @RequestParam(required = true) MultipartFile image) {
        
        InstructorDetailResponse instructor = instructorService.createInstructor(request, image);
        return ResponseEntity.ok(ApiResponse.success("강사가 등록되었습니다.", instructor));
    }
    
    /**
     * 강사 정보 수정
     * PUT /api/instructors/{id}
     */
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<InstructorDetailResponse>> updateInstructor(
            @PathVariable Long id,
            @Valid @ModelAttribute InstructorCreateRequest request,
            @RequestParam(required = false) MultipartFile image) {
        
        InstructorDetailResponse instructor = instructorService.updateInstructor(id, request, image);
        return ResponseEntity.ok(ApiResponse.success("강사 정보가 수정되었습니다.", instructor));
    }
    
    /**
     * 강사 계좌 정보 변경 (출근부 앱용)
     * PUT /api/instructors/{instructorId}/bank-info
     */
    @PutMapping("/{instructorId}/bank-info")
    public ResponseEntity<ApiResponse<InstructorDetailResponse>> updateBankInfo(
            @PathVariable Long instructorId,
            @Valid @RequestBody BankInfoUpdateRequest request) {
        
        InstructorDetailResponse response = instructorService.updateBankInfo(
            instructorId, 
            request.getBankName(), 
            request.getAccountNumber()
        );
        
        return ResponseEntity.ok(ApiResponse.success("계좌 정보가 변경되었습니다.", response));
    }
    
    /**
     * 강사에게 userId 연결
     * PATCH /api/instructors/{id}/link-user/{userId}
     */
    @PatchMapping("/{id}/link-user/{userId}")
    public ResponseEntity<ApiResponse<InstructorDetailResponse>> linkUserToInstructor(
            @PathVariable Long id,
            @PathVariable Long userId) {
        
        Instructor instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("강사를 찾을 수 없습니다."));
        
        // 이미 다른 강사에 연결되어 있는지 확인
        instructorRepository.findByUserId(userId).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new RuntimeException("해당 사용자는 이미 다른 강사에 연결되어 있습니다.");
            }
        });
        
        instructor.setUserId(userId);
        instructorRepository.save(instructor);
        
        InstructorDetailResponse response = instructorService.getInstructorDetail(id);
        return ResponseEntity.ok(ApiResponse.success("강사에게 사용자가 연결되었습니다.", response));
    }
    
    /**
     * 강사에게 강의 할당
     * POST /api/instructors/{instructorId}/assign-courses
     * Request Body: { 
     *   "schoolName": "서울초등학교",  // 선택사항 (현재는 무시)
     *   "materialIds": [1, 2, 3],
     *   "studentCount": 30,
     *   "startDate": "2025-02-01",
     *   "endDate": "2025-03-31"
     * }
     */
    @PostMapping("/{instructorId}/assign-courses")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> assignCourses(
            @PathVariable Long instructorId,
            @RequestBody Map<String, Object> request) {
        
        // schoolName 필드는 받지만 현재는 무시 (나중에 사용 예정)
        String schoolName = request.get("schoolName") != null ? request.get("schoolName").toString() : null;
        
        // courseIds 또는 materialIds 둘 다 지원
        List<Long> courseIds = null;
        
        if (request.get("courseIds") != null) {
            Object courseIdsObj = request.get("courseIds");
            if (courseIdsObj instanceof List) {
                courseIds = ((List<?>) courseIdsObj).stream()
                    .map(obj -> {
                        if (obj instanceof Number) {
                            return ((Number) obj).longValue();
                        }
                        return Long.parseLong(obj.toString());
                    })
                    .collect(Collectors.toList());
            }
        } else if (request.get("materialIds") != null) {
            Object materialIdsObj = request.get("materialIds");
            if (materialIdsObj instanceof List) {
                courseIds = ((List<?>) materialIdsObj).stream()
                    .map(obj -> {
                        if (obj instanceof Number) {
                            return ((Number) obj).longValue();
                        }
                        return Long.parseLong(obj.toString());
                    })
                    .collect(Collectors.toList());
            }
        }
        
        if (courseIds == null || courseIds.isEmpty()) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("할당할 강의 ID 목록은 필수입니다. (courseIds 또는 materialIds)")
            );
        }
        
        // 수강 정보 파싱
        Integer studentCount = null;
        LocalDate startDate = null;
        LocalDate endDate = null;
        
        try {
            if (request.get("studentCount") != null) {
                Object studentCountObj = request.get("studentCount");
                if (studentCountObj instanceof Number) {
                    studentCount = ((Number) studentCountObj).intValue();
                } else {
                    studentCount = Integer.parseInt(studentCountObj.toString());
                }
                
                if (studentCount <= 0) {
                    return ResponseEntity.badRequest().body(
                        ApiResponse.error("수강 인원은 1명 이상이어야 합니다.")
                    );
                }
            }
            
            if (request.get("startDate") != null) {
                startDate = LocalDate.parse(request.get("startDate").toString());
            }
            
            if (request.get("endDate") != null) {
                endDate = LocalDate.parse(request.get("endDate").toString());
            }
            
            // 날짜 유효성 검사
            if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("종료일은 시작일 이후여야 합니다.")
                );
            }
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("날짜 형식이 올바르지 않습니다. (YYYY-MM-DD 형식 사용)")
            );
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("수강 인원은 숫자여야 합니다.")
            );
        }
        
        // 강사 존재 확인
        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new RuntimeException("강사를 찾을 수 없습니다."));
        
        int assignedCount = 0;
        int skippedCount = 0;
        
        for (Long courseId : courseIds) {
            // 이미 할당된 강의인지 확인
            if (instructorCourseRepository.existsByInstructorIdAndLearningMaterialId(instructorId, courseId)) {
                skippedCount++;
                continue;
            }
            
            // 학습자료 존재 확인
            LearningMaterial material = learningMaterialRepository.findById(courseId)
                    .orElse(null);
            
            if (material == null) {
                skippedCount++;
                continue;
            }
            
            // 강의 할당 (수강 정보 포함)
            InstructorCourse instructorCourse = new InstructorCourse(
                instructor, 
                material, 
                studentCount, 
                startDate, 
                endDate
            );
            instructorCourseRepository.save(instructorCourse);
            assignedCount++;
        }
        
        Map<String, Object> result = Map.of(
            "assignedCount", assignedCount,
            "skippedCount", skippedCount,
            "totalRequested", courseIds.size()
        );
        
        return ResponseEntity.ok(
            ApiResponse.success(
                String.format("%d개의 강의가 할당되었습니다. (중복/오류: %d개)", assignedCount, skippedCount),
                result
            )
        );
    }
    
    /**
     * 강사에게 할당된 강의 목록 조회 (수강 정보 포함)
     * GET /api/instructors/{instructorId}/courses
     * 
     * 주의: 이 API는 class-groups 데이터를 반환합니다.
     * 학교명 기반으로 그룹화된 강의 목록을 제공합니다.
     */
    @GetMapping("/{instructorId}/courses")
    public ResponseEntity<ApiResponse<List<com.nallijaku.backend.dto.ClassGroupResponse>>> getInstructorCourses(
            @PathVariable Long instructorId) {
        
        // 강사 존재 확인
        if (!instructorRepository.existsById(instructorId)) {
            return ResponseEntity.notFound().build();
        }
        
        // class-groups 데이터 조회
        List<com.nallijaku.backend.entity.InstructorClassGroup> classGroups = 
            instructorClassGroupRepository.findByInstructorIdWithCourses(instructorId);
        
        // 각 강의 그룹의 학습자료에 차시 정보 로드 (선택된 차시만 필터링)
        classGroups.forEach(classGroup -> {
            classGroup.getCourses().forEach(course -> {
                com.nallijaku.backend.entity.LearningMaterial material = course.getLearningMaterial();
                
                // 모든 차시 로드
                List<com.nallijaku.backend.dto.LessonResponse> allLessons = 
                    lessonService.getLessonsByCourseId(material.getId());
                
                // selectedLessons가 있으면 필터링, 없으면 전체 반환
                String selectedLessonsJson = course.getSelectedLessons();
                if (selectedLessonsJson != null && !selectedLessonsJson.trim().isEmpty()) {
                    try {
                        // JSON 파싱: "[13,15,20]" -> List<Long>
                        com.fasterxml.jackson.databind.ObjectMapper mapper = 
                            new com.fasterxml.jackson.databind.ObjectMapper();
                        List<Long> selectedIds = mapper.readValue(
                            selectedLessonsJson, 
                            new com.fasterxml.jackson.core.type.TypeReference<List<Long>>() {}
                        );
                        
                        // 선택된 차시만 필터링
                        List<com.nallijaku.backend.dto.LessonResponse> filteredLessons = allLessons.stream()
                            .filter(lesson -> selectedIds.contains(lesson.getId()))
                            .collect(Collectors.toList());
                        
                        material.setLessons(filteredLessons);
                    } catch (Exception e) {
                        // JSON 파싱 실패 시 전체 차시 반환
                        System.err.println("selectedLessons JSON 파싱 실패: " + e.getMessage());
                        material.setLessons(allLessons);
                    }
                } else {
                    // selectedLessons가 없으면 전체 차시 반환
                    material.setLessons(allLessons);
                }
            });
        });
        
        List<com.nallijaku.backend.dto.ClassGroupResponse> responses = classGroups.stream()
                .map(com.nallijaku.backend.dto.ClassGroupResponse::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(
            ApiResponse.success("할당된 강의 그룹 목록 조회 성공", responses)
        );
    }
    
    /**
     * 강사에게 할당된 강의 삭제
     * DELETE /api/instructors/{instructorId}/courses/{courseId}
     */
    @DeleteMapping("/{instructorId}/courses/{courseId}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteInstructorCourse(
            @PathVariable Long instructorId,
            @PathVariable Long courseId) {
        
        // 강사 존재 확인
        if (!instructorRepository.existsById(instructorId)) {
            return ResponseEntity.notFound().build();
        }
        
        // 강의 할당 존재 확인
        InstructorCourse instructorCourse = instructorCourseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("할당된 강의를 찾을 수 없습니다."));
        
        // 해당 강사의 강의인지 확인
        if (!instructorCourse.getInstructor().getId().equals(instructorId)) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("해당 강사의 강의가 아닙니다.")
            );
        }
        
        instructorCourseRepository.delete(instructorCourse);
        
        return ResponseEntity.ok(
            ApiResponse.success("강의 할당이 삭제되었습니다.", null)
        );
    }
    
    /**
     * 강의 공지사항 및 링크 업데이트
     * PUT /api/instructors/{instructorId}/courses/{courseId}/announcement
     * Request Body: { "announcement": "공지사항 내용", "classLink": "https://zoom.us/..." }
     */
    @PutMapping("/{instructorId}/courses/{courseId}/announcement")
    @Transactional
    public ResponseEntity<ApiResponse<InstructorCourseResponse>> updateCourseAnnouncement(
            @PathVariable Long instructorId,
            @PathVariable Long courseId,
            @RequestBody Map<String, String> request) {
        
        // 강사 존재 확인
        if (!instructorRepository.existsById(instructorId)) {
            return ResponseEntity.notFound().build();
        }
        
        // 강의 할당 존재 확인
        InstructorCourse instructorCourse = instructorCourseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("할당된 강의를 찾을 수 없습니다."));
        
        // 해당 강사의 강의인지 확인
        if (!instructorCourse.getInstructor().getId().equals(instructorId)) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("해당 강사의 강의가 아닙니다.")
            );
        }
        
        // 공지사항 및 링크 업데이트
        if (request.containsKey("announcement")) {
            instructorCourse.setAnnouncement(request.get("announcement"));
        }
        if (request.containsKey("classLink")) {
            instructorCourse.setClassLink(request.get("classLink"));
        }
        
        instructorCourseRepository.save(instructorCourse);
        
        return ResponseEntity.ok(
            ApiResponse.success("공지사항이 업데이트되었습니다.", new InstructorCourseResponse(instructorCourse))
        );
    }
    
    /**
     * 강사 삭제
     * DELETE /api/instructors/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteInstructor(@PathVariable Long id) {
        instructorService.deleteInstructor(id);
        return ResponseEntity.ok(ApiResponse.success("강사가 삭제되었습니다.", null));
    }
    
    // ==================== 강의 그룹 관리 API ====================
    
    /**
     * 강의 그룹 할당
     * POST /api/instructors/{instructorId}/class-groups
     */
    @PostMapping("/{instructorId}/class-groups")
    @Transactional
    public ResponseEntity<ApiResponse<com.nallijaku.backend.dto.ClassGroupResponse>> createClassGroup(
            @PathVariable Long instructorId,
            @Valid @RequestBody com.nallijaku.backend.dto.ClassGroupRequest request) {
        
        // 강사 존재 확인
        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new RuntimeException("강사를 찾을 수 없습니다."));
        
        // 날짜 유효성 검사
        if (request.getEndDate().isBefore(request.getStartDate())) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("종료일은 시작일 이후여야 합니다.")
            );
        }
        
        // 시간 유효성 검사
        java.time.LocalTime startTime = null;
        java.time.LocalTime endTime = null;
        
        try {
            startTime = java.time.LocalTime.parse(request.getStartTime());
            endTime = java.time.LocalTime.parse(request.getEndTime());
            
            if (!endTime.isAfter(startTime)) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("종료 시간은 시작 시간보다 이후여야 합니다.")
                );
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("시간 형식이 올바르지 않습니다. (HH:mm 형식 사용)")
            );
        }
        
        // 요일 유효성 검사
        List<String> validDays = List.of("월", "화", "수", "목", "금", "토", "일");
        List<String> invalidDays = request.getDayOfWeek().stream()
            .filter(day -> !validDays.contains(day))
            .collect(Collectors.toList());
        
        if (!invalidDays.isEmpty()) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("유효하지 않은 요일이 포함되어 있습니다: " + String.join(", ", invalidDays))
            );
        }
        
        // 강의 그룹 생성
        com.nallijaku.backend.entity.InstructorClassGroup classGroup = 
            new com.nallijaku.backend.entity.InstructorClassGroup(
                instructor,
                request.getSchoolName(),
                request.getStudentCount(),
                request.getStartDate(),
                request.getEndDate()
            );
        
        // 요일 및 시간 정보 설정
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            classGroup.setDayOfWeek(mapper.writeValueAsString(request.getDayOfWeek()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("요일 정보 처리 중 오류가 발생했습니다.")
            );
        }
        
        classGroup.setStartTime(startTime);
        classGroup.setEndTime(endTime);
        
        // 위치 정보 설정
        classGroup.setLocationName(request.getLocationName());
        classGroup.setLatitude(request.getLatitude());
        classGroup.setLongitude(request.getLongitude());
        classGroup.setAddress(request.getAddress());
        
        // courseDetails를 Map으로 변환 (materialId -> contentIds)
        Map<Long, List<Long>> selectedLessonsMap = new HashMap<>();
        if (request.getCourseDetails() != null && !request.getCourseDetails().isEmpty()) {
            for (com.nallijaku.backend.dto.ClassGroupRequest.CourseDetail detail : request.getCourseDetails()) {
                selectedLessonsMap.put(detail.getMaterialId(), detail.getContentIds());
            }
        }
        
        // 강의 추가
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        for (Long materialId : request.getMaterialIds()) {
            LearningMaterial material = learningMaterialRepository.findById(materialId)
                    .orElseThrow(() -> new RuntimeException("학습자료를 찾을 수 없습니다. ID: " + materialId));
            
            com.nallijaku.backend.entity.InstructorClassGroupCourse course = 
                new com.nallijaku.backend.entity.InstructorClassGroupCourse(classGroup, material);
            
            // 선택된 차시 정보 저장
            if (selectedLessonsMap.containsKey(materialId)) {
                try {
                    String selectedLessonsJson = mapper.writeValueAsString(selectedLessonsMap.get(materialId));
                    course.setSelectedLessons(selectedLessonsJson);
                    System.out.println("강의 ID " + materialId + "의 선택된 차시: " + selectedLessonsJson);
                } catch (Exception e) {
                    System.err.println("selectedLessons JSON 변환 실패: " + e.getMessage());
                }
            }
            
            classGroup.addCourse(course);
        }
        
        // 저장
        com.nallijaku.backend.entity.InstructorClassGroup saved = instructorClassGroupRepository.save(classGroup);
        
        return ResponseEntity.status(201).body(
            ApiResponse.success("강의 그룹이 할당되었습니다.", new com.nallijaku.backend.dto.ClassGroupResponse(saved))
        );
    }
    
    /**
     * 강의 그룹 목록 조회
     * GET /api/instructors/{instructorId}/class-groups
     */
    @GetMapping("/{instructorId}/class-groups")
    public ResponseEntity<ApiResponse<List<com.nallijaku.backend.dto.ClassGroupResponse>>> getClassGroups(
            @PathVariable Long instructorId) {
        
        // 강사 존재 확인
        if (!instructorRepository.existsById(instructorId)) {
            return ResponseEntity.notFound().build();
        }
        
        List<com.nallijaku.backend.entity.InstructorClassGroup> classGroups = 
            instructorClassGroupRepository.findByInstructorIdWithCourses(instructorId);
        
        List<com.nallijaku.backend.dto.ClassGroupResponse> responses = classGroups.stream()
                .map(com.nallijaku.backend.dto.ClassGroupResponse::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(
            ApiResponse.success("강의 그룹 목록 조회 성공", responses)
        );
    }
    
    /**
     * 강의 그룹 삭제
     * DELETE /api/instructors/{instructorId}/class-groups/{groupId}
     */
    @DeleteMapping("/{instructorId}/class-groups/{groupId}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteClassGroup(
            @PathVariable Long instructorId,
            @PathVariable Long groupId) {
        
        // 강사 존재 확인
        if (!instructorRepository.existsById(instructorId)) {
            return ResponseEntity.notFound().build();
        }
        
        // 강의 그룹 존재 확인
        com.nallijaku.backend.entity.InstructorClassGroup classGroup = 
            instructorClassGroupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("강의 그룹을 찾을 수 없습니다."));
        
        // 해당 강사의 그룹인지 확인
        if (!classGroup.getInstructor().getId().equals(instructorId)) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("해당 강사의 강의 그룹이 아닙니다.")
            );
        }
        
        instructorClassGroupRepository.delete(classGroup);
        
        return ResponseEntity.ok(
            ApiResponse.success("강의 그룹이 삭제되었습니다.", null)
        );
    }
    
    /**
     * 강의 그룹 공지사항 업데이트
     * PUT /api/instructors/{instructorId}/class-groups/{groupId}/announcement
     */
    @PutMapping("/{instructorId}/class-groups/{groupId}/announcement")
    @Transactional
    public ResponseEntity<ApiResponse<com.nallijaku.backend.dto.ClassGroupResponse>> updateClassGroupAnnouncement(
            @PathVariable Long instructorId,
            @PathVariable Long groupId,
            @RequestBody Map<String, String> request) {
        
        // 강사 존재 확인
        if (!instructorRepository.existsById(instructorId)) {
            return ResponseEntity.notFound().build();
        }
        
        // 강의 그룹 존재 확인
        com.nallijaku.backend.entity.InstructorClassGroup classGroup = 
            instructorClassGroupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("강의 그룹을 찾을 수 없습니다."));
        
        // 해당 강사의 그룹인지 확인
        if (!classGroup.getInstructor().getId().equals(instructorId)) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("해당 강사의 강의 그룹이 아닙니다.")
            );
        }
        
        // 공지사항 및 링크 업데이트
        if (request.containsKey("classLink")) {
            classGroup.setClassLink(request.get("classLink"));
        }
        if (request.containsKey("announcement")) {
            classGroup.setAnnouncement(request.get("announcement"));
        }
        
        com.nallijaku.backend.entity.InstructorClassGroup updated = 
            instructorClassGroupRepository.save(classGroup);
        
        return ResponseEntity.ok(
            ApiResponse.success("공지사항이 업데이트되었습니다.", 
                new com.nallijaku.backend.dto.ClassGroupResponse(updated))
        );
    }
}
