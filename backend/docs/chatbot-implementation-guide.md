# 날리자쿠 챗봇 구현 가이드

**목표**: Gemini API를 사용한 Stateless 챗봇 구현  
**작성일**: 2026-01-26  
**난이도**: 중급

---

## 목차
1. [개요](#1-개요)
2. [사전 준비](#2-사전-준비)
3. [백엔드 구현](#3-백엔드-구현)
4. [프론트엔드 구현](#4-프론트엔드-구현)
5. [배포](#5-배포)
6. [테스트](#6-테스트)
7. [모니터링 & 개선](#7-모니터링--개선)

---

## 1. 개요

### 1.1 아키텍처

```
사용자 (웹 브라우저)
    ↓
프론트엔드 (Next.js)
    ↓ POST /api/chatbot/message
백엔드 (Spring Boot)
    ↓
ChatbotService
    ├─ 키워드 필터링 (전처리)
    ├─ Gemini API 호출
    ├─ 응답 검증 (후처리)
    └─ 로깅
    ↓
응답 반환
```

### 1.2 기술 스택

**백엔드**:
- Spring Boot 3.2.1
- Google Gemini API (Java SDK)
- MySQL (대화 로그 저장)

**프론트엔드**:
- Next.js 14
- React 18
- Tailwind CSS

### 1.3 주요 기능

✅ 교육 강의 정보 안내  
✅ 범위 외 질문 거절  
✅ 대화 로그 저장  
✅ 관리자 대시보드 (향후)

---

## 2. 사전 준비

### 2.1 Gemini API 키 발급

1. Google AI Studio 접속: https://makersuite.google.com/app/apikey
2. "Create API Key" 클릭
3. API 키 복사 (예: `AIzaSyC...`)

### 2.2 환경 변수 설정

**로컬 개발 (application-local.yml)**:
```yaml
# Gemini API 설정
gemini:
  api-key: ${GEMINI_API_KEY:your-api-key-here}
  model: gemini-1.5-flash
  temperature: 0.3
  max-tokens: 500
```

**운영 환경 (application-prod.yml)**:
```yaml
gemini:
  api-key: ${GEMINI_API_KEY}  # 환경변수로 관리
  model: gemini-1.5-flash
  temperature: 0.3
  max-tokens: 500
```

**서버 환경변수 설정**:
```bash
# SSH 접속
ssh -i ~/.ssh/nallijaku-key.pem ubuntu@13.209.55.84

# 환경변수 파일 수정
sudo nano /opt/nallijaku/app.env

# 추가
GEMINI_API_KEY=your-actual-api-key-here

# 서비스 재시작
sudo systemctl restart nallijaku
```

### 2.3 의존성 추가

**pom.xml**:
```xml
<!-- Google Generative AI (Gemini) -->
<dependency>
    <groupId>com.google.cloud</groupId>
    <artifactId>google-cloud-aiplatform</artifactId>
    <version>3.35.0</version>
</dependency>

<!-- 또는 직접 HTTP 클라이언트 사용 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

---

## 3. 백엔드 구현

### 3.1 디렉토리 구조

```
backend/src/main/java/com/nallijaku/backend/
├── controller/
│   └── ChatbotController.java          # 챗봇 API 엔드포인트
├── service/
│   ├── ChatbotService.java             # 챗봇 비즈니스 로직
│   └── GeminiApiService.java           # Gemini API 호출
├── dto/
│   ├── ChatbotRequest.java             # 요청 DTO
│   ├── ChatbotResponse.java            # 응답 DTO
│   └── ChatbotSuggestion.java          # 추천 질문 DTO
├── entity/
│   └── ChatbotLog.java                 # 대화 로그 엔티티
├── repository/
│   └── ChatbotLogRepository.java       # 로그 저장소
├── config/
│   └── GeminiConfig.java               # Gemini 설정
└── exception/
    └── ChatbotException.java           # 챗봇 예외
```

### 3.2 구현 순서

#### Step 1: DTO 생성

**ChatbotRequest.java**:
```java
package com.nallijaku.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChatbotRequest {
    
    @NotBlank(message = "메시지는 필수입니다")
    @Size(max = 500, message = "메시지는 500자 이하여야 합니다")
    private String message;
    
    private String sessionId;  // 선택적 (프론트엔드 생성)
    
    // Getters and Setters
}
```

**ChatbotResponse.java**:
```java
package com.nallijaku.backend.dto;

import java.util.List;

public class ChatbotResponse {
    
    private String reply;
    private List<String> suggestions;
    private List<ChatbotAction> actions;
    private boolean isOutOfScope;  // 범위 외 질문 여부
    
    // Getters and Setters
}
```

**ChatbotAction.java**:
```java
package com.nallijaku.backend.dto;

public class ChatbotAction {
    
    private String type;   // "link", "button", "form"
    private String label;
    private String url;
    private Object data;
    
    // Getters and Setters
}
```

#### Step 2: Entity 생성

**ChatbotLog.java**:
```java
package com.nallijaku.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "chatbot_logs")
public class ChatbotLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "session_id", length = 100)
    private String sessionId;
    
    @Column(name = "user_message", columnDefinition = "TEXT", nullable = false)
    private String userMessage;
    
    @Column(name = "bot_reply", columnDefinition = "TEXT", nullable = false)
    private String botReply;
    
    @Column(name = "is_out_of_scope")
    private Boolean isOutOfScope = false;
    
    @Column(name = "response_time_ms")
    private Integer responseTimeMs;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Getters and Setters
}
```

#### Step 3: Repository 생성

**ChatbotLogRepository.java**:
```java
package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.ChatbotLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatbotLogRepository extends JpaRepository<ChatbotLog, Long> {
    
    List<ChatbotLog> findBySessionIdOrderByCreatedAtDesc(String sessionId);
    
    List<ChatbotLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    Long countByIsOutOfScope(Boolean isOutOfScope);
}
```

#### Step 4: Gemini API Service 생성

**GeminiApiService.java**:
```java
package com.nallijaku.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class GeminiApiService {
    
    private static final Logger log = LoggerFactory.getLogger(GeminiApiService.class);
    
    @Value("${gemini.api-key}")
    private String apiKey;
    
    @Value("${gemini.model:gemini-1.5-flash}")
    private String model;
    
    @Value("${gemini.temperature:0.3}")
    private Double temperature;
    
    @Value("${gemini.max-tokens:500}")
    private Integer maxTokens;
    
    private final WebClient webClient;
    
    public GeminiApiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
            .baseUrl("https://generativelanguage.googleapis.com/v1beta")
            .build();
    }
    
    public String generateResponse(String userMessage, String systemInstruction) {
        // Gemini API 호출 로직
        // 실제 구현은 다음 섹션 참조
        return "응답";
    }
}
```

#### Step 5: Chatbot Service 생성

**ChatbotService.java**:
```java
package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.*;
import com.nallijaku.backend.entity.ChatbotLog;
import com.nallijaku.backend.repository.ChatbotLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;

@Service
public class ChatbotService {
    
    private static final Logger log = LoggerFactory.getLogger(ChatbotService.class);
    
    @Autowired
    private GeminiApiService geminiApiService;
    
    @Autowired
    private ChatbotLogRepository chatbotLogRepository;
    
    // 금지 키워드 (범위 외 질문)
    private static final Set<String> BLOCKED_KEYWORDS = Set.of(
        "날씨", "weather", "기온", "비", "눈",
        "시간", "시계", "알람",
        "뉴스", "정치", "연예인",
        "음식", "맛집", "레시피",
        "게임", "영화", "드라마"
    );
    
    // 허용 키워드 (교육 관련)
    private static final Set<String> ALLOWED_KEYWORDS = Set.of(
        "드론", "교육", "강의", "수업", "과정",
        "AI", "인공지능", "머신러닝",
        "창업", "스타트업", "사업",
        "환경", "친환경", "재생에너지",
        "가격", "비용", "신청", "문의",
        "강사", "선생님"
    );
    
    public ChatbotResponse processMessage(ChatbotRequest request) {
        long startTime = System.currentTimeMillis();
        
        String userMessage = request.getMessage().trim();
        
        // 1. 전처리: 금지 키워드 체크
        if (containsBlockedKeyword(userMessage)) {
            return createOutOfScopeResponse(request, startTime);
        }
        
        // 2. Gemini API 호출
        String systemInstruction = buildSystemInstruction();
        String geminiReply = geminiApiService.generateResponse(userMessage, systemInstruction);
        
        // 3. 후처리: 응답 검증
        if (isResponseOutOfScope(geminiReply)) {
            return createOutOfScopeResponse(request, startTime);
        }
        
        // 4. 응답 생성
        ChatbotResponse response = new ChatbotResponse();
        response.setReply(geminiReply);
        response.setSuggestions(generateSuggestions(userMessage));
        response.setActions(generateActions(userMessage));
        response.setOutOfScope(false);
        
        // 5. 로그 저장
        saveLog(request, response, startTime);
        
        return response;
    }
    
    private boolean containsBlockedKeyword(String message) {
        String lowerMessage = message.toLowerCase();
        return BLOCKED_KEYWORDS.stream()
            .anyMatch(lowerMessage::contains);
    }
    
    private ChatbotResponse createOutOfScopeResponse(ChatbotRequest request, long startTime) {
        ChatbotResponse response = new ChatbotResponse();
        response.setReply(getRandomOutOfScopeMessage());
        response.setSuggestions(Arrays.asList(
            "드론 교육 과정 보기",
            "AI 교육 알아보기",
            "교육 문의하기"
        ));
        response.setOutOfScope(true);
        
        saveLog(request, response, startTime);
        return response;
    }
    
    private String getRandomOutOfScopeMessage() {
        List<String> messages = Arrays.asList(
            "죄송합니다. 저는 날리자쿠의 교육 강의 정보에 대해서만 안내해 드릴 수 있습니다.",
            "그 질문은 제가 답변드리기 어렵네요. 드론, AI, 창업, 환경 교육에 대해 궁금하신 점이 있으신가요?",
            "날리자쿠의 교육 과정에 대해 물어보세요! 드론, AI, 창업, 환경 분야의 강의를 안내해 드립니다."
        );
        return messages.get(new Random().nextInt(messages.size()));
    }
    
    private String buildSystemInstruction() {
        return """
            당신은 '날리자쿠'의 고객 지원 챗봇입니다.
            
            **역할 제한:**
            - 오직 날리자쿠의 드론/AI/창업/환경 교육 강의에 대해서만 답변합니다
            - 날씨, 뉴스, 일반 상식 등 교육과 무관한 질문에는 답변하지 않습니다
            
            **답변 가능 주제:**
            - 강의 정보 (가격, 일정, 내용, 난이도)
            - 강사 소개
            - 신청 방법
            - 교육 문의
            
            **답변 스타일:**
            - 친절하고 전문적으로
            - 간결하게 (3-4문장)
            - 이모지 적절히 사용
            """;
    }
}
```

#### Step 6: Controller 생성

**ChatbotController.java**:
```java
package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.ChatbotRequest;
import com.nallijaku.backend.dto.ChatbotResponse;
import com.nallijaku.backend.service.ChatbotService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chatbot")
public class ChatbotController {
    
    private static final Logger log = LoggerFactory.getLogger(ChatbotController.class);
    
    @Autowired
    private ChatbotService chatbotService;
    
    /**
     * 챗봇 메시지 처리
     * POST /api/chatbot/message
     */
    @PostMapping("/message")
    public ResponseEntity<ApiResponse<ChatbotResponse>> sendMessage(
            @Valid @RequestBody ChatbotRequest request) {
        
        log.info("챗봇 메시지 수신: {}", request.getMessage());
        
        ChatbotResponse response = chatbotService.processMessage(request);
        
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "응답 생성 완료",
            response
        ));
    }
    
    /**
     * 챗봇 상태 확인
     * GET /api/chatbot/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "챗봇 서비스 정상",
            "OK"
        ));
    }
}
```

#### Step 7: SecurityConfig 업데이트

**SecurityConfig.java**에 추가:
```java
// 챗봇 API - 공개 (인증 불필요)
.requestMatchers(HttpMethod.POST, "/chatbot/message").permitAll()
.requestMatchers(HttpMethod.GET, "/chatbot/health").permitAll()
```

#### Step 8: DB 마이그레이션

**V7__add_chatbot_logs_table.sql**:
```sql
-- 챗봇 대화 로그 테이블
CREATE TABLE IF NOT EXISTS chatbot_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) COMMENT '세션 ID (프론트엔드 생성)',
    user_message TEXT NOT NULL COMMENT '사용자 메시지',
    bot_reply TEXT NOT NULL COMMENT '챗봇 응답',
    is_out_of_scope BOOLEAN DEFAULT FALSE COMMENT '범위 외 질문 여부',
    response_time_ms INT COMMENT '응답 시간 (밀리초)',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_session_id (session_id),
    INDEX idx_created_at (created_at),
    INDEX idx_out_of_scope (is_out_of_scope)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='챗봇 대화 로그';
```

---

## 4. 프론트엔드 구현

### 4.1 디렉토리 구조

```
frontend-reference/src/
├── components/
│   └── Chatbot.tsx                    # 챗봇 UI 컴포넌트
├── services/
│   └── chatbotService.ts              # API 호출
├── styles/
│   └── Chatbot.module.css             # 챗봇 스타일
└── types/
    └── chatbot.ts                     # 타입 정의
```

### 4.2 구현 순서

#### Step 1: 타입 정의

**src/types/chatbot.ts**:
```typescript
export interface ChatMessage {
  id: string;
  role: 'user' | 'bot';
  content: string;
  timestamp: Date;
  suggestions?: string[];
  actions?: ChatAction[];
}

export interface ChatAction {
  type: 'link' | 'button' | 'form';
  label: string;
  url?: string;
  data?: any;
}

export interface ChatbotRequest {
  message: string;
  sessionId?: string;
}

export interface ChatbotResponse {
  reply: string;
  suggestions: string[];
  actions: ChatAction[];
  isOutOfScope: boolean;
}
```

#### Step 2: API Service

**src/services/chatbotService.ts**:
```typescript
import { ChatbotRequest, ChatbotResponse } from '@/types/chatbot';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'https://api.nallijaku.com/api';

export const chatbotService = {
  async sendMessage(request: ChatbotRequest): Promise<ChatbotResponse> {
    const response = await fetch(`${API_BASE_URL}/chatbot/message`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(request),
    });

    if (!response.ok) {
      throw new Error('챗봇 응답 실패');
    }

    const result = await response.json();
    return result.data;
  },
};
```

#### Step 3: 챗봇 컴포넌트

**src/components/Chatbot.tsx**:
```typescript
'use client';

import { useState, useRef, useEffect } from 'react';
import { ChatMessage } from '@/types/chatbot';
import { chatbotService } from '@/services/chatbotService';
import styles from '@/styles/Chatbot.module.css';

export default function Chatbot() {
  const [isOpen, setIsOpen] = useState(false);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [inputValue, setInputValue] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [sessionId] = useState(() => `session-${Date.now()}`);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  // 초기 환영 메시지
  useEffect(() => {
    if (isOpen && messages.length === 0) {
      setMessages([{
        id: 'welcome',
        role: 'bot',
        content: '안녕하세요! 날리자쿠 교육 안내 챗봇입니다. 🚁\n드론, AI, 창업, 환경 교육에 대해 궁금하신 점을 물어보세요!',
        timestamp: new Date(),
        suggestions: [
          '드론 교육 과정이 뭐가 있나요?',
          '가격이 얼마인가요?',
          '교육 문의하고 싶어요'
        ]
      }]);
    }
  }, [isOpen]);

  // 자동 스크롤
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSendMessage = async (text?: string) => {
    const messageText = text || inputValue.trim();
    if (!messageText || isLoading) return;

    // 사용자 메시지 추가
    const userMessage: ChatMessage = {
      id: `user-${Date.now()}`,
      role: 'user',
      content: messageText,
      timestamp: new Date(),
    };
    setMessages(prev => [...prev, userMessage]);
    setInputValue('');
    setIsLoading(true);

    try {
      // API 호출
      const response = await chatbotService.sendMessage({
        message: messageText,
        sessionId,
      });

      // 봇 응답 추가
      const botMessage: ChatMessage = {
        id: `bot-${Date.now()}`,
        role: 'bot',
        content: response.reply,
        timestamp: new Date(),
        suggestions: response.suggestions,
        actions: response.actions,
      };
      setMessages(prev => [...prev, botMessage]);
    } catch (error) {
      console.error('챗봇 오류:', error);
      const errorMessage: ChatMessage = {
        id: `error-${Date.now()}`,
        role: 'bot',
        content: '죄송합니다. 일시적인 오류가 발생했습니다. 잠시 후 다시 시도해주세요.',
        timestamp: new Date(),
      };
      setMessages(prev => [...prev, errorMessage]);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <>
      {/* 챗봇 버튼 */}
      <button
        className={styles.chatbotButton}
        onClick={() => setIsOpen(!isOpen)}
        aria-label="챗봇 열기"
      >
        💬
      </button>

      {/* 챗봇 창 */}
      {isOpen && (
        <div className={styles.chatbotWindow}>
          {/* 헤더 */}
          <div className={styles.chatbotHeader}>
            <h3>날리자쿠 챗봇</h3>
            <button onClick={() => setIsOpen(false)}>✕</button>
          </div>

          {/* 메시지 목록 */}
          <div className={styles.chatbotMessages}>
            {messages.map(msg => (
              <div key={msg.id} className={styles[`message-${msg.role}`]}>
                <div className={styles.messageContent}>
                  {msg.content}
                </div>
                {msg.suggestions && (
                  <div className={styles.suggestions}>
                    {msg.suggestions.map((suggestion, idx) => (
                      <button
                        key={idx}
                        onClick={() => handleSendMessage(suggestion)}
                        className={styles.suggestionButton}
                      >
                        {suggestion}
                      </button>
                    ))}
                  </div>
                )}
              </div>
            ))}
            {isLoading && (
              <div className={styles.messageBot}>
                <div className={styles.typing}>
                  <span></span><span></span><span></span>
                </div>
              </div>
            )}
            <div ref={messagesEndRef} />
          </div>

          {/* 입력창 */}
          <div className={styles.chatbotInput}>
            <input
              type="text"
              value={inputValue}
              onChange={(e) => setInputValue(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && handleSendMessage()}
              placeholder="메시지를 입력하세요..."
              disabled={isLoading}
            />
            <button onClick={() => handleSendMessage()} disabled={isLoading}>
              전송
            </button>
          </div>
        </div>
      )}
    </>
  );
}
```

#### Step 4: 스타일링

**src/styles/Chatbot.module.css**:
```css
/* 챗봇 버튼 */
.chatbotButton {
  position: fixed;
  bottom: 20px;
  right: 20px;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  font-size: 28px;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  transition: transform 0.2s;
}

.chatbotButton:hover {
  transform: scale(1.1);
}

/* 챗봇 창 */
.chatbotWindow {
  position: fixed;
  bottom: 90px;
  right: 20px;
  width: 380px;
  height: 600px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  z-index: 1000;
  overflow: hidden;
}

/* 헤더 */
.chatbotHeader {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 16px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chatbotHeader h3 {
  margin: 0;
  font-size: 18px;
}

.chatbotHeader button {
  background: none;
  border: none;
  color: white;
  font-size: 24px;
  cursor: pointer;
}

/* 메시지 영역 */
.chatbotMessages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f7f7f7;
}

.messageUser,
.messageBot {
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
}

.messageUser {
  align-items: flex-end;
}

.messageBot {
  align-items: flex-start;
}

.messageContent {
  max-width: 80%;
  padding: 12px 16px;
  border-radius: 12px;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.messageUser .messageContent {
  background: #667eea;
  color: white;
}

.messageBot .messageContent {
  background: white;
  color: #333;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 추천 질문 */
.suggestions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 8px;
  max-width: 80%;
}

.suggestionButton {
  padding: 8px 12px;
  background: white;
  border: 1px solid #667eea;
  color: #667eea;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  text-align: left;
  transition: all 0.2s;
}

.suggestionButton:hover {
  background: #667eea;
  color: white;
}

/* 타이핑 애니메이션 */
.typing {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background: white;
  border-radius: 12px;
}

.typing span {
  width: 8px;
  height: 8px;
  background: #667eea;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.typing span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-10px);
  }
}

/* 입력창 */
.chatbotInput {
  display: flex;
  padding: 16px;
  background: white;
  border-top: 1px solid #e0e0e0;
}

.chatbotInput input {
  flex: 1;
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
}

.chatbotInput input:focus {
  border-color: #667eea;
}

.chatbotInput button {
  margin-left: 8px;
  padding: 12px 20px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}

.chatbotInput button:hover:not(:disabled) {
  background: #5568d3;
}

.chatbotInput button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 모바일 대응 */
@media (max-width: 768px) {
  .chatbotWindow {
    width: calc(100vw - 40px);
    height: calc(100vh - 120px);
    bottom: 80px;
    right: 20px;
  }
}
```

#### Step 5: 메인 페이지에 추가

**src/app/page.tsx**:
```typescript
import Chatbot from '@/components/Chatbot';

export default function Home() {
  return (
    <main>
      {/* 기존 컨텐츠 */}
      
      {/* 챗봇 추가 */}
      <Chatbot />
    </main>
  );
}
```

---

## 5. 배포

### 5.1 백엔드 배포

```bash
# 1. 로컬에서 빌드
cd backend
./mvnw clean package -DskipTests

# 2. 배포 스크립트 실행
cd deploy
./deploy.cmd

# 3. 환경변수 설정 확인
ssh -i ~/.ssh/nallijaku-key.pem ubuntu@13.209.55.84
cat /opt/nallijaku/app.env
# GEMINI_API_KEY가 있는지 확인

# 4. 서비스 재시작
sudo systemctl restart nallijaku
sudo systemctl status nallijaku
```

### 5.2 DB 마이그레이션

```bash
cd backend/deploy
./apply-migration.cmd
```

### 5.3 프론트엔드 배포

```bash
cd frontend-reference

# 환경변수 설정
echo "NEXT_PUBLIC_API_URL=https://api.nallijaku.com/api" > .env.production

# 빌드
npm run build

# 배포 (Vercel 예시)
vercel --prod
```

---

## 6. 테스트

### 6.1 백엔드 API 테스트

**Postman/cURL**:
```bash
# 챗봇 메시지 전송
curl -X POST https://api.nallijaku.com/api/chatbot/message \
  -H "Content-Type: application/json" \
  -d '{
    "message": "드론 교육 가격이 얼마인가요?",
    "sessionId": "test-session-123"
  }'

# 예상 응답
{
  "success": true,
  "message": "응답 생성 완료",
  "data": {
    "reply": "드론 기초 완성 과정은 30만원입니다...",
    "suggestions": ["코스 상세보기", "신청하기"],
    "actions": [...],
    "isOutOfScope": false
  }
}
```

### 6.2 범위 외 질문 테스트

```bash
# 날씨 질문
curl -X POST https://api.nallijaku.com/api/chatbot/message \
  -H "Content-Type: application/json" \
  -d '{"message": "오늘 날씨 어때?"}'

# 예상 응답
{
  "data": {
    "reply": "죄송합니다. 저는 날리자쿠의 교육 강의 정보에 대해서만...",
    "isOutOfScope": true
  }
}
```

### 6.3 프론트엔드 테스트

1. 브라우저에서 https://nallijaku.com 접속
2. 우측 하단 챗봇 버튼 클릭
3. 테스트 시나리오:
   - ✅ "드론 교육이 뭐가 있나요?"
   - ✅ "가격이 얼마인가요?"
   - ❌ "오늘 날씨 어때?"
   - ❌ "점심 뭐 먹을까?"

### 6.4 성능 테스트

```bash
# Apache Bench로 부하 테스트
ab -n 100 -c 10 -p request.json -T application/json \
  https://api.nallijaku.com/api/chatbot/message

# request.json
{"message": "드론 교육 알려주세요"}
```

---

## 7. 모니터링 & 개선

### 7.1 로그 분석

**자주 묻는 질문 TOP 10 조회**:
```sql
SELECT 
    user_message,
    COUNT(*) as count
FROM chatbot_logs
WHERE is_out_of_scope = FALSE
GROUP BY user_message
ORDER BY count DESC
LIMIT 10;
```

**범위 외 질문 분석**:
```sql
SELECT 
    user_message,
    COUNT(*) as count
FROM chatbot_logs
WHERE is_out_of_scope = TRUE
GROUP BY user_message
ORDER BY count DESC
LIMIT 10;
```

**평균 응답 시간**:
```sql
SELECT 
    AVG(response_time_ms) as avg_response_time,
    MAX(response_time_ms) as max_response_time,
    MIN(response_time_ms) as min_response_time
FROM chatbot_logs
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY);
```

### 7.2 프롬프트 개선

**분석 결과 기반 프롬프트 업데이트**:

```java
// ChatbotService.java의 buildSystemInstruction() 메서드 수정

private String buildSystemInstruction() {
    return """
        당신은 '날리자쿠'의 고객 지원 챗봇입니다.
        
        **회사 정보:**
        - 날리자쿠는 드론, AI, 창업, 환경 교육 전문 기업입니다
        - 초등학생부터 성인까지 다양한 교육 과정을 제공합니다
        
        **주요 교육 과정:**
        1. 드론 기초 완성 과정 (30만원, 8차시)
        2. 드론 조종 실전 (35만원, 10차시)
        3. AI 기초 과정 (25만원, 6차시)
        4. 창업 실전 과정 (40만원, 12차시)
        
        **강사진:**
        - 김동연: 드론 전문가, 10년 경력
        - 한상민: AI 전문가, 대학 교수
        - 이민상: 창업 멘토, 스타트업 대표
        - 박승원: 환경 전문가
        
        **답변 가이드:**
        - 가격 문의 시 → 구체적인 금액과 차시 안내
        - 신청 문의 시 → /education-intro 페이지 안내
        - 강사 문의 시 → 강사 소개 페이지 링크 제공
        - 범위 외 질문 시 → 정중히 거절
        
        **응답 예시:**
        
        Q: 드론 교육 가격이 얼마인가요?
        A: 드론 기초 완성 과정은 30만원입니다. 8차시로 구성되어 있으며, 
           드론의 기초부터 실전 조종까지 배우실 수 있습니다. 
           더 자세한 내용을 보시겠어요? 📚
        
        Q: 신청은 어떻게 하나요?
        A: 교육 신청은 간단합니다! 
           1. 원하는 과정 선택
           2. 교육 문의 폼 작성
           3. 담당자 연락 대기
           교육 문의 페이지로 안내해 드릴까요? ✨
        """;
}
```

### 7.3 키워드 업데이트

**로그 분석 후 키워드 추가**:

```java
// 실제 사용자 질문 분석 후 업데이트
private static final Set<String> BLOCKED_KEYWORDS = Set.of(
    // 기존
    "날씨", "weather", "기온", "비", "눈",
    // 추가 (로그 분석 결과)
    "주식", "코인", "비트코인",
    "로또", "복권",
    "연애", "결혼"
);

private static final Set<String> ALLOWED_KEYWORDS = Set.of(
    // 기존
    "드론", "교육", "강의",
    // 추가 (자주 사용되는 표현)
    "수업", "배우다", "학습",
    "얼마", "비용", "금액",
    "언제", "일정", "시간",
    "어디", "장소", "위치"
);
```

### 7.4 관리자 대시보드 (향후)

**AdminChatbotController.java**:
```java
@RestController
@RequestMapping("/admin/chatbot")
public class AdminChatbotController {
    
    @GetMapping("/stats")
    public ResponseEntity<ChatbotStats> getStats() {
        // 통계 조회
    }
    
    @GetMapping("/logs")
    public ResponseEntity<List<ChatbotLog>> getLogs() {
        // 로그 조회
    }
    
    @GetMapping("/frequent-questions")
    public ResponseEntity<List<FrequentQuestion>> getFrequentQuestions() {
        // 자주 묻는 질문
    }
}
```

---

## 8. 비용 관리

### 8.1 Gemini API 비용

**Gemini 1.5 Flash 가격 (2026년 1월 기준)**:
- 입력: $0.075 / 1M tokens
- 출력: $0.30 / 1M tokens

**예상 비용 계산**:
```
일일 사용자: 100명
평균 대화: 5회/사용자
총 요청: 500회/일

평균 입력: 50 tokens
평균 출력: 200 tokens

일일 비용:
- 입력: 500 * 50 * $0.075 / 1,000,000 = $0.0019
- 출력: 500 * 200 * $0.30 / 1,000,000 = $0.03
- 합계: $0.032/일 ≈ $1/월

→ 매우 저렴!
```

### 8.2 비용 절감 팁

1. **캐싱 활용**:
```java
// 자주 묻는 질문은 캐시에서 응답
private Map<String, String> faqCache = new HashMap<>();

public ChatbotResponse processMessage(ChatbotRequest request) {
    String cached = faqCache.get(request.getMessage());
    if (cached != null) {
        return createCachedResponse(cached);
    }
    // Gemini API 호출
}
```

2. **Rate Limiting**:
```java
// 사용자당 분당 10회 제한
@RateLimiter(name = "chatbot", fallbackMethod = "rateLimitFallback")
public ChatbotResponse processMessage(ChatbotRequest request) {
    // ...
}
```

3. **토큰 제한**:
```yaml
gemini:
  max-tokens: 300  # 500 → 300으로 줄이기
```

---

## 9. 트러블슈팅

### 문제 1: Gemini API 응답 느림

**원인**: 네트워크 지연 또는 API 부하

**해결**:
```java
// Timeout 설정
webClient.mutate()
    .responseTimeout(Duration.ofSeconds(5))
    .build();

// 타임아웃 시 기본 응답
try {
    return geminiApiService.generateResponse(message);
} catch (TimeoutException e) {
    return "죄송합니다. 응답이 지연되고 있습니다. 잠시 후 다시 시도해주세요.";
}
```

### 문제 2: 범위 외 질문을 답변함

**원인**: 프롬프트가 약하거나 키워드 필터 누락

**해결**:
1. System Instruction 강화
2. Few-shot examples 추가
3. 키워드 필터 업데이트
4. 응답 후처리 강화

### 문제 3: DB 로그 테이블 용량 증가

**원인**: 로그 무제한 저장

**해결**:
```sql
-- 30일 이상 된 로그 삭제 (크론잡)
DELETE FROM chatbot_logs 
WHERE created_at < DATE_SUB(NOW(), INTERVAL 30 DAY);

-- 또는 파티셔닝
ALTER TABLE chatbot_logs 
PARTITION BY RANGE (YEAR(created_at)) (
    PARTITION p2026 VALUES LESS THAN (2027),
    PARTITION p2027 VALUES LESS THAN (2028)
);
```

---

## 10. 체크리스트

### 개발 완료 체크리스트

- [ ] Gemini API 키 발급
- [ ] 백엔드 DTO/Entity/Repository 생성
- [ ] GeminiApiService 구현
- [ ] ChatbotService 구현
- [ ] ChatbotController 구현
- [ ] SecurityConfig 업데이트
- [ ] DB 마이그레이션 실행
- [ ] 프론트엔드 컴포넌트 구현
- [ ] API 연동 테스트
- [ ] 범위 외 질문 테스트
- [ ] 성능 테스트
- [ ] 배포

### 운영 체크리스트

- [ ] 로그 모니터링 설정
- [ ] 비용 알림 설정
- [ ] 백업 정책 수립
- [ ] 장애 대응 매뉴얼 작성
- [ ] 사용자 피드백 수집 방법 마련

---

## 참고 자료

- [Gemini API 문서](https://ai.google.dev/docs)
- [Spring WebClient 가이드](https://docs.spring.io/spring-framework/reference/web/webflux-webclient.html)
- [Next.js 공식 문서](https://nextjs.org/docs)
- 프로젝트 API 명세서: `backend/docs/날리자쿠-API-명세서.md`
