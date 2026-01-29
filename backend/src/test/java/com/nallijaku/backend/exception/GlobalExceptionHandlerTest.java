package com.nallijaku.backend.exception;

import com.nallijaku.backend.dto.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Arrays;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("GlobalExceptionHandler 테스트")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("유효성 검증 실패 예외 처리")
    void handleValidationExceptions() {
        // given
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError1 = new FieldError("object", "email", "이메일 형식이 올바르지 않습니다");
        FieldError fieldError2 = new FieldError("object", "password", "비밀번호는 8자 이상이어야 합니다");
        
        when(bindingResult.getAllErrors()).thenReturn(Arrays.asList(fieldError1, fieldError2));
        
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);

        // when
        ResponseEntity<ApiResponse<Map<String, String>>> response = 
            exceptionHandler.handleValidationExceptions(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).isEqualTo("입력 데이터가 올바르지 않습니다.");
        assertThat(response.getBody().getData()).containsKey("email");
        assertThat(response.getBody().getData()).containsKey("password");
    }

    @Test
    @DisplayName("문의를 찾을 수 없는 예외 처리")
    void handleInquiryNotFoundException() {
        // given
        InquiryNotFoundException exception = new InquiryNotFoundException(1L);

        // when
        ResponseEntity<ApiResponse<Void>> response = 
            exceptionHandler.handleInquiryNotFoundException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).contains("문의를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("지원서를 찾을 수 없는 예외 처리")
    void handleApplicationNotFoundException() {
        // given
        ApplicationNotFoundException exception = new ApplicationNotFoundException("지원서를 찾을 수 없습니다");

        // when
        ResponseEntity<ApiResponse<Void>> response = 
            exceptionHandler.handleApplicationNotFoundException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).isEqualTo("지원서를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("학습자료를 찾을 수 없는 예외 처리")
    void handleMaterialNotFoundException() {
        // given
        MaterialNotFoundException exception = new MaterialNotFoundException("학습자료를 찾을 수 없습니다");

        // when
        ResponseEntity<ApiResponse<Void>> response = 
            exceptionHandler.handleMaterialNotFoundException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).isEqualTo("학습자료를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("강사를 찾을 수 없는 예외 처리")
    void handleInstructorNotFoundException() {
        // given
        InstructorNotFoundException exception = new InstructorNotFoundException("강사를 찾을 수 없습니다");

        // when
        ResponseEntity<ApiResponse<Void>> response = 
            exceptionHandler.handleInstructorNotFoundException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).isEqualTo("강사를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("차시를 찾을 수 없는 예외 처리")
    void handleLessonNotFoundException() {
        // given
        LessonNotFoundException exception = new LessonNotFoundException("차시를 찾을 수 없습니다");

        // when
        ResponseEntity<ApiResponse<Void>> response = 
            exceptionHandler.handleLessonNotFoundException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).isEqualTo("차시를 찾을 수 없습니다");
    }

    @Test
    @DisplayName("잘못된 인수 예외 처리")
    void handleIllegalArgumentException() {
        // given
        IllegalArgumentException exception = new IllegalArgumentException("잘못된 인수입니다");

        // when
        ResponseEntity<ApiResponse<Void>> response = 
            exceptionHandler.handleIllegalArgumentException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).isEqualTo("잘못된 인수입니다");
    }

    @Test
    @DisplayName("잘못된 상태 예외 처리")
    void handleIllegalStateException() {
        // given
        IllegalStateException exception = new IllegalStateException("잘못된 상태입니다");

        // when
        ResponseEntity<ApiResponse<Void>> response = 
            exceptionHandler.handleIllegalStateException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).isEqualTo("잘못된 상태입니다");
    }

    @Test
    @DisplayName("런타임 예외 처리")
    void handleRuntimeException() {
        // given
        RuntimeException exception = new RuntimeException("런타임 에러 발생");

        // when
        ResponseEntity<ApiResponse<Void>> response = 
            exceptionHandler.handleRuntimeException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).isEqualTo("런타임 에러 발생");
    }

    @Test
    @DisplayName("일반 예외 처리")
    void handleGenericException() {
        // given
        Exception exception = new Exception("서버 에러 발생");

        // when
        ResponseEntity<ApiResponse<Map<String, String>>> response = 
            exceptionHandler.handleGenericException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getError()).contains("서버 내부 오류가 발생했습니다");
        assertThat(response.getBody().getData()).containsKey("type");
        assertThat(response.getBody().getData()).containsKey("message");
        assertThat(response.getBody().getData()).containsKey("cause");
    }

    @Test
    @DisplayName("일반 예외 처리 - cause가 있는 경우")
    void handleGenericException_WithCause() {
        // given
        Exception cause = new Exception("원인 예외");
        Exception exception = new Exception("서버 에러 발생", cause);

        // when
        ResponseEntity<ApiResponse<Map<String, String>>> response = 
            exceptionHandler.handleGenericException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData().get("cause")).isEqualTo("원인 예외");
    }

    @Test
    @DisplayName("일반 예외 처리 - cause가 없는 경우")
    void handleGenericException_WithoutCause() {
        // given
        Exception exception = new Exception("서버 에러 발생");

        // when
        ResponseEntity<ApiResponse<Map<String, String>>> response = 
            exceptionHandler.handleGenericException(exception);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData().get("cause")).isEqualTo("없음");
    }
}
