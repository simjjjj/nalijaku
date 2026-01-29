package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.CourseResponse;
import com.nallijaku.backend.entity.Course;
import com.nallijaku.backend.repository.CourseRepository;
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
@DisplayName("CourseService 테스트")
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    private Course course;

    @BeforeEach
    void setUp() {
        course = new Course();
        course.setId(1L);
        course.setTitle("드론 기초 과정");
        course.setDescription("드론 기초 교육");
        course.setCategory("드론");
        course.setThumbnail("/images/drone.jpg");
        course.setDifficulty("초급");
        course.setDuration("8차시");
        course.setDisplayOrder(0);
    }

    @Test
    @DisplayName("모든 코스 조회")
    void getAllCourses() {
        // given
        when(courseRepository.findAllByOrderByDisplayOrderAsc())
            .thenReturn(Arrays.asList(course));

        // when
        List<CourseResponse> result = courseService.getAllCourses();

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("드론 기초 과정");
    }

    @Test
    @DisplayName("카테고리별 코스 조회")
    void getCoursesByCategory() {
        // given
        when(courseRepository.findByCategoryOrderByDisplayOrderAsc("드론"))
            .thenReturn(Arrays.asList(course));

        // when
        List<CourseResponse> result = courseService.getCoursesByCategory("드론");

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isEqualTo("드론");
    }

    @Test
    @DisplayName("코스 상세 조회")
    void getCourseById() {
        // given
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        // when
        CourseResponse result = courseService.getCourseById(1L);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("드론 기초 과정");
    }

    @Test
    @DisplayName("코스 상세 조회 실패 - 존재하지 않는 코스")
    void getCourseById_NotFound() {
        // given
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> courseService.getCourseById(999L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("코스를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("코스 생성")
    void createCourse() {
        // given
        when(courseRepository.count()).thenReturn(0L);
        when(courseRepository.save(any(Course.class))).thenReturn(course);

        // when
        CourseResponse result = courseService.createCourse(
            "드론 기초 과정",
            "드론 기초 교육",
            "드론",
            "/images/drone.jpg",
            "초급",
            "8차시"
        );

        // then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("드론 기초 과정");
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    @DisplayName("코스 수정")
    void updateCourse() {
        // given
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(courseRepository.save(any(Course.class))).thenReturn(course);

        // when
        CourseResponse result = courseService.updateCourse(
            1L,
            "드론 고급 과정",
            "드론 고급 교육",
            "드론",
            "/images/drone2.jpg",
            "고급",
            "12차시"
        );

        // then
        assertThat(result).isNotNull();
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    @DisplayName("코스 삭제")
    void deleteCourse() {
        // given
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        // when
        courseService.deleteCourse(1L);

        // then
        verify(courseRepository).delete(course);
    }

    @Test
    @DisplayName("코스 삭제 실패 - 존재하지 않는 코스")
    void deleteCourse_NotFound() {
        // given
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> courseService.deleteCourse(999L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("코스를 찾을 수 없습니다");
    }
}
