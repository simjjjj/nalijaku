package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.InquiryCreateRequest;
import com.nallijaku.backend.dto.InquiryResponse;
import com.nallijaku.backend.entity.Course;
import com.nallijaku.backend.entity.Inquiry;
import com.nallijaku.backend.entity.User;
import com.nallijaku.backend.repository.CourseRepository;
import com.nallijaku.backend.repository.InquiryRepository;
import com.nallijaku.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InquiryService 테스트")
class InquiryServiceTest {

    @Mock
    private InquiryRepository inquiryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private InquiryService inquiryService;

    private User user;
    private Course course;
    private Inquiry inquiry;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        course = new Course();
        course.setId(1L);
        course.setTitle("드론 기초 과정");
        course.setCategory("드론");

        inquiry = new Inquiry();
        inquiry.setId(1L);
        inquiry.setUser(user);
        inquiry.setOrganizationName("테스트 학교");
        inquiry.setContactPerson("홍길동");
        inquiry.setPhone("01012345678");
        inquiry.setEmail("test@example.com");
        inquiry.setStudentCount("30명");
        inquiry.setPreferredDate("2024-03-01");
        inquiry.setMessage("문의 내용");
        inquiry.setStatus(Inquiry.InquiryStatus.PENDING);
    }

    @Test
    @DisplayName("문의 생성 성공")
    void createInquiry_Success() {
        // given
        InquiryCreateRequest request = new InquiryCreateRequest();
        request.setOrganizationName("테스트 학교");
        request.setContactPerson("홍길동");
        request.setPhone("01012345678");
        request.setEmail("test@example.com");
        request.setStudentCount("30명");
        request.setPreferredDate("2024-03-01");
        request.setMessage("문의 내용");
        request.setCourseIds(Arrays.asList(1L));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(inquiryRepository.save(any(Inquiry.class))).thenReturn(inquiry);

        // when
        InquiryResponse result = inquiryService.createInquiry(1L, request);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getOrganizationName()).isEqualTo("테스트 학교");
        verify(inquiryRepository).save(any(Inquiry.class));
    }

    @Test
    @DisplayName("문의 생성 실패 - 사용자 없음")
    void createInquiry_UserNotFound() {
        // given
        InquiryCreateRequest request = new InquiryCreateRequest();
        request.setCourseIds(Arrays.asList(1L));
        
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inquiryService.createInquiry(999L, request))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("사용자를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("문의 생성 실패 - 코스 없음")
    void createInquiry_CourseNotFound() {
        // given
        InquiryCreateRequest request = new InquiryCreateRequest();
        request.setCourseIds(Arrays.asList(999L));
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inquiryService.createInquiry(1L, request))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("코스를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("내 문의 목록 조회")
    void getMyInquiries() {
        // given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(inquiryRepository.findByUserOrderByCreatedAtDesc(user))
            .thenReturn(Arrays.asList(inquiry));

        // when
        List<InquiryResponse> result = inquiryService.getMyInquiries(1L);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrganizationName()).isEqualTo("테스트 학교");
    }

    @Test
    @DisplayName("모든 문의 목록 조회")
    void getAllInquiries() {
        // given
        when(inquiryRepository.findAllByOrderByCreatedAtDesc())
            .thenReturn(Arrays.asList(inquiry));

        // when
        List<InquiryResponse> result = inquiryService.getAllInquiries();

        // then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("문의 상세 조회")
    void getInquiry() {
        // given
        when(inquiryRepository.findById(1L)).thenReturn(Optional.of(inquiry));

        // when
        InquiryResponse result = inquiryService.getInquiry(1L);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getOrganizationName()).isEqualTo("테스트 학교");
    }

    @Test
    @DisplayName("문의 상태 변경")
    void updateStatus() {
        // given
        when(inquiryRepository.findById(1L)).thenReturn(Optional.of(inquiry));
        when(inquiryRepository.save(any(Inquiry.class))).thenReturn(inquiry);

        // when
        InquiryResponse result = inquiryService.updateStatus(1L, "COMPLETED");

        // then
        assertThat(result).isNotNull();
        verify(inquiryRepository).save(any(Inquiry.class));
    }

    @Test
    @DisplayName("문의 상태 변경 실패 - 유효하지 않은 상태")
    void updateStatus_InvalidStatus() {
        // given
        when(inquiryRepository.findById(1L)).thenReturn(Optional.of(inquiry));

        // when & then
        assertThatThrownBy(() -> inquiryService.updateStatus(1L, "INVALID_STATUS"))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("유효하지 않은 상태값입니다");
    }
}
