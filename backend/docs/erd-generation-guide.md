# MySQL Workbench ERD 생성 가이드

## 📋 개요

운영 서버의 실제 데이터베이스 구조를 기반으로 ERD(Entity Relationship Diagram)를 생성하는 방법입니다.

---

## 🔧 방법 1: Reverse Engineering (추천)

MySQL Workbench의 Reverse Engineering 기능을 사용하여 운영 서버에서 직접 ERD를 생성합니다.

### 1단계: 운영 서버 연결 설정

1. MySQL Workbench 실행
2. **Database** → **Manage Connections** 클릭
3. **New** 버튼 클릭
4. 연결 정보 입력:

```
Connection Name: Nallijaku Production
Connection Method: Standard TCP/IP over SSH

SSH 설정:
- SSH Hostname: 13.209.55.84
- SSH Username: ubuntu
- SSH Key File: C:\Users\82105\.ssh\nallijaku-key.pem

MySQL 설정:
- MySQL Hostname: 127.0.0.1
- MySQL Server Port: 3306
- Username: nallijaku_prod_user
- Password: password123!
- Default Schema: nallijaku_prod_db
```

5. **Test Connection** 클릭하여 연결 확인
6. **OK** 클릭

### 2단계: Reverse Engineering 실행

1. **Database** → **Reverse Engineer** 클릭
2. 방금 만든 연결 선택: **Nallijaku Production**
3. **Next** 클릭
4. **Password** 입력: `password123!`
5. **Next** 클릭
6. **Select Schemas**: `nallijaku_prod_db` 선택
7. **Next** 클릭
8. **Select Objects**: 모든 테이블 선택 (기본값)
9. **Next** 클릭
10. **Execute** 클릭
11. 완료되면 **Next** → **Close**

### 3단계: ERD 확인 및 편집

- 자동으로 EER Diagram이 생성됩니다
- 테이블 위치를 드래그하여 정리
- **Model** → **Auto-arrange** → **Circular** 또는 **Hierarchical** 선택

### 4단계: ERD 저장

1. **File** → **Save Model As**
2. 파일명: `nallijaku-erd.mwb`
3. 위치: `backend/architecture/`

### 5단계: 이미지로 내보내기

1. **File** → **Export** → **Export as PNG**
2. 파일명: `nallijaku-erd.png`
3. 위치: `backend/architecture/`

---

## 🔧 방법 2: 스키마 파일로 생성

SSH 접속이 어려운 경우 스키마 파일을 추출하여 사용합니다.

### 1단계: 스키마 추출

로컬 PC에서:

```powershell
cd backend\deploy
.\export-schema.cmd
```

`schema-export.sql` 파일이 생성됩니다.

### 2단계: 로컬 DB에 임포트

```powershell
# 로컬 MySQL에 임시 DB 생성
mysql -u root -p -e "CREATE DATABASE nallijaku_erd_temp;"

# 스키마 임포트
mysql -u root -p nallijaku_erd_temp < schema-export.sql
```

### 3단계: Reverse Engineering

1. MySQL Workbench에서 로컬 연결 사용
2. **Database** → **Reverse Engineer**
3. 로컬 연결 선택
4. `nallijaku_erd_temp` 스키마 선택
5. 나머지는 방법 1과 동일

### 4단계: 정리

```powershell
# 임시 DB 삭제
mysql -u root -p -e "DROP DATABASE nallijaku_erd_temp;"
```

---

## 📊 현재 데이터베이스 구조

### 주요 테이블 목록

#### 1. 사용자 관련
- **user**: 사용자 정보 (회원)
- **refresh_token**: JWT 리프레시 토큰

#### 2. 학습자료 관련
- **learning_materials**: 학습자료 (강의)
- **category**: 카테고리 (계층 구조)
- **cart_item**: 장바구니

#### 3. 강사 관련
- **instructor**: 강사 정보
- **instructor_courses**: 강사-강의 매핑 (구버전)
- **instructor_class_groups**: 강의 그룹 (학교별)
- **instructor_class_group_courses**: 그룹-강의 매핑

#### 4. 레슨 관련
- **lesson**: 레슨 정보
- **lesson_learning_materials**: 레슨-학습자료 매핑

#### 5. 문의 관련
- **education_inquiry**: 교육 문의
- **partner_application**: 파트너 신청

### 주요 관계 (Foreign Keys)

```
user (1) ─────< (N) cart_item
user (1) ─────< (N) instructor
user (1) ─────< (N) refresh_token

category (1) ─────< (N) category (self-reference: parent_id)
category (1) ─────< (N) learning_materials

learning_materials (1) ─────< (N) cart_item
learning_materials (N) ─────< (N) lesson_learning_materials

instructor (1) ─────< (N) instructor_courses
instructor (1) ─────< (N) instructor_class_groups

instructor_class_groups (1) ─────< (N) instructor_class_group_courses

lesson (1) ─────< (N) lesson_learning_materials
```

---

## 🎨 ERD 레이아웃 권장사항

### 그룹별 배치

```
┌─────────────────────────────────────────────────────────┐
│                     사용자 영역                          │
│  ┌──────┐         ┌───────────────┐                     │
│  │ user │────────<│ refresh_token │                     │
│  └──────┘         └───────────────┘                     │
│     │                                                    │
│     ├────────────────────────────────────┐              │
│     │                                    │              │
│     ▼                                    ▼              │
│  ┌────────────┐                    ┌────────────┐      │
│  │ instructor │                    │ cart_item  │      │
│  └────────────┘                    └────────────┘      │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                   학습자료 영역                          │
│  ┌──────────┐                                           │
│  │ category │◄──┐ (self-reference)                     │
│  └──────────┘   │                                       │
│       │         │                                       │
│       ▼         │                                       │
│  ┌────────────────────┐                                │
│  │ learning_materials │                                │
│  └────────────────────┘                                │
│           │                                             │
│           ▼                                             │
│  ┌──────────────────────────────┐                      │
│  │ lesson_learning_materials    │                      │
│  └──────────────────────────────┘                      │
│           │                                             │
│           ▼                                             │
│      ┌────────┐                                         │
│      │ lesson │                                         │
│      └────────┘                                         │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                    강사 영역                             │
│  ┌────────────┐                                         │
│  │ instructor │                                         │
│  └────────────┘                                         │
│       │                                                 │
│       ├──────────────────────┐                          │
│       │                      │                          │
│       ▼                      ▼                          │
│  ┌──────────────────┐  ┌──────────────────────────┐   │
│  │instructor_courses│  │instructor_class_groups   │   │
│  └──────────────────┘  └──────────────────────────┘   │
│                              │                          │
│                              ▼                          │
│                    ┌────────────────────────────────┐  │
│                    │instructor_class_group_courses │  │
│                    └────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                    문의 영역                             │
│  ┌────────────────────┐    ┌─────────────────────┐    │
│  │ education_inquiry  │    │ partner_application │    │
│  └────────────────────┘    └─────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

---

## 🔍 ERD 검증 체크리스트

생성된 ERD를 확인할 때 다음 사항을 체크하세요:

### 테이블 확인
- [ ] 모든 테이블이 포함되어 있는가?
- [ ] 테이블명이 정확한가?
- [ ] 컬럼명과 타입이 정확한가?

### 관계 확인
- [ ] Foreign Key 관계가 모두 표시되는가?
- [ ] 관계의 방향(1:N, N:M)이 정확한가?
- [ ] Self-reference 관계가 표시되는가? (category의 parent_id)

### 인덱스 확인
- [ ] Primary Key가 표시되는가?
- [ ] Foreign Key 인덱스가 표시되는가?
- [ ] 추가 인덱스가 표시되는가? (display_order 등)

### 제약조건 확인
- [ ] NOT NULL 제약이 표시되는가?
- [ ] UNIQUE 제약이 표시되는가?
- [ ] DEFAULT 값이 표시되는가?

---

## 📝 ERD 주석 추가

ERD 생성 후 각 테이블에 주석을 추가하면 이해하기 쉽습니다:

1. 테이블 더블클릭
2. **Comments** 탭 선택
3. 설명 입력:

```
user: 사용자 정보 (학생, 강사, 관리자)
learning_materials: 학습자료 (강의 콘텐츠)
category: 카테고리 (계층 구조 지원)
instructor: 강사 정보
instructor_class_groups: 학교별 강의 그룹
cart_item: 장바구니
lesson: 레슨 정보
education_inquiry: 교육 문의
partner_application: 파트너 신청
```

---

## 🚀 빠른 시작

```powershell
# 1. 스키마 추출
cd backend\deploy
.\export-schema.cmd

# 2. MySQL Workbench 실행
# 3. Database → Reverse Engineer
# 4. 운영 서버 연결 선택
# 5. nallijaku_prod_db 선택
# 6. 모든 테이블 선택
# 7. Execute

# 8. ERD 저장
# File → Save Model As → backend/architecture/nallijaku-erd.mwb

# 9. 이미지 내보내기
# File → Export → Export as PNG → backend/architecture/nallijaku-erd.png
```

---

## 📞 문의

ERD 생성 중 문제가 발생하면 알려주세요!

**작성일**: 2026-01-19
