# MySQL Workbench ERD 생성 - 단계별 상세 가이드

## 📋 준비물

- MySQL Workbench 8.0 이상
- SSH 키 파일: `C:\Users\82105\.ssh\nallijaku-key.pem`
- 운영 서버 접속 정보

---

## 🔧 1단계: MySQL Workbench 연결 설정

### 1-1. MySQL Workbench 실행

1. MySQL Workbench를 실행합니다
2. 메인 화면이 나타납니다

### 1-2. 연결 관리 화면 열기

1. 상단 메뉴에서 **Database** 클릭
2. 드롭다운 메뉴에서 **Manage Connections...** 클릭
3. "Manage Server Connections" 창이 열립니다

### 1-3. 새 연결 생성

1. 왼쪽 하단의 **New** 버튼 클릭
2. 오른쪽에 연결 설정 폼이 나타납니다

### 1-4. 연결 정보 입력

#### Connection 탭

**기본 정보**:
```
Connection Name: Nallijaku Production
Connection Method: Standard TCP/IP over SSH (드롭다운에서 선택)
```

**SSH 설정 (Parameters 섹션)**:
```
SSH Hostname: 13.209.55.84
SSH Username: ubuntu
SSH Password: (비워둠)
SSH Key File: C:\Users\82105\.ssh\nallijaku-key.pem
```

**SSH Key File 선택 방법**:
1. "SSH Key File" 옆의 📁 버튼 클릭
2. 파일 탐색기에서 `C:\Users\82105\.ssh\` 폴더로 이동
3. `nallijaku-key.pem` 파일 선택
4. **열기** 클릭

**MySQL 설정 (Parameters 섹션)**:
```
MySQL Hostname: 127.0.0.1 (또는 localhost)
MySQL Server Port: 3306
Username: nallijaku_prod_user
Password: (아래 Store in Vault 클릭해서 입력)
Default Schema: nallijaku_prod_db
```

**비밀번호 저장**:
1. "Password" 옆의 **Store in Vault...** 버튼 클릭
2. 팝업창에 `password123!` 입력
3. **OK** 클릭

### 1-5. 연결 테스트

1. 하단의 **Test Connection** 버튼 클릭
2. SSH 연결 확인 메시지가 나타나면 **Continue** 클릭
3. "Successfully made the MySQL connection" 메시지가 나타나면 성공!
4. **OK** 클릭

### 1-6. 연결 저장

1. 우측 하단의 **OK** 버튼 클릭
2. "Manage Server Connections" 창이 닫힙니다
3. 메인 화면에 "Nallijaku Production" 연결이 추가됩니다

---

## 🔄 2단계: Reverse Engineering 실행

### 2-1. Reverse Engineer 시작

1. 상단 메뉴에서 **Database** 클릭
2. 드롭다운 메뉴에서 **Reverse Engineer...** 클릭
3. "Reverse Engineer Database" 마법사가 시작됩니다

### 2-2. 연결 선택 (1/6 단계)

**화면**: "Set Parameters for Connecting to a DBMS"

1. "Stored Connection" 드롭다운에서 **Nallijaku Production** 선택
2. 자동으로 연결 정보가 채워집니다
3. 우측 하단의 **Next >** 버튼 클릭

### 2-3. 연결 확인 (2/6 단계)

**화면**: "Connect to DBMS"

1. SSH 터널이 자동으로 연결됩니다
2. "Connecting to MySQL server..." 메시지가 나타납니다
3. 연결 성공 시 자동으로 다음 단계로 진행됩니다

**만약 비밀번호를 묻는다면**:
- `password123!` 입력
- **OK** 클릭

### 2-4. 스키마 선택 (3/6 단계)

**화면**: "Select Schemas"

1. 사용 가능한 스키마 목록이 나타납니다:
   ```
   ☐ information_schema
   ☐ mysql
   ☑ nallijaku_prod_db  ← 이것만 체크!
   ☐ performance_schema
   ☐ sys
   ```

2. **nallijaku_prod_db**만 체크 (✓)
3. 우측 하단의 **Next >** 버튼 클릭

### 2-5. 스키마 정보 가져오기 (4/6 단계)

**화면**: "Retrieve Objects"

1. "Retrieving object lists..." 메시지가 나타납니다
2. 자동으로 테이블 목록을 가져옵니다
3. 완료되면 자동으로 다음 단계로 진행됩니다

### 2-6. 객체 선택 (5/6 단계)

**화면**: "Select Objects"

1. 가져올 객체 유형을 선택합니다:
   ```
   ☑ Import MySQL Table Objects  ← 체크!
   ☑ Import MySQL View Objects   ← 체크 (있다면)
   ☑ Import MySQL Routine Objects ← 체크 (있다면)
   ```

2. 하단에 테이블 목록이 나타납니다:
   ```
   ☑ cart_item
   ☑ category
   ☑ education_inquiry
   ☑ instructor
   ☑ instructor_class_group_courses
   ☑ instructor_class_groups
   ☑ instructor_courses
   ☑ learning_materials
   ☑ lesson
   ☑ lesson_learning_materials
   ☑ partner_application
   ☑ refresh_token
   ☑ user
   ```

3. **모든 테이블이 체크되어 있는지 확인** (기본값)
4. 특정 테이블만 선택하려면 개별 체크/해제 가능
5. 우측 하단의 **Next >** 버튼 클릭

### 2-7. Reverse Engineering 실행 (6/6 단계)

**화면**: "Reverse Engineer Progress"

1. 중앙에 **Execute >** 버튼이 보입니다
2. **Execute >** 버튼 클릭
3. 진행 상황이 표시됩니다:
   ```
   Reverse engineering cart_item...
   Reverse engineering category...
   Reverse engineering education_inquiry...
   ...
   Reverse engineering completed successfully.
   ```

4. 모든 작업이 완료되면 "Results" 섹션에 성공 메시지가 나타납니다
5. 우측 하단의 **Next >** 버튼 클릭

### 2-8. 완료

**화면**: "Reverse Engineer Finished"

1. 요약 정보가 표시됩니다:
   ```
   Successfully reverse engineered 13 tables
   Successfully reverse engineered 0 views
   Successfully reverse engineered 0 routines
   ```

2. 우측 하단의 **Close** 버튼 클릭
3. 메인 화면으로 돌아옵니다

---

## 🎨 3단계: EER Diagram 생성

### 3-1. Model 패널 표시하기

**Model 패널이 안 보이는 경우**:

1. 상단 메뉴에서 **View** 클릭
2. **Panels** → **Show Panel** → **Model Overview** 선택
3. 또는 **Model** → **Model Overview** 선택
4. 좌측에 "Model Overview" 패널이 나타납니다

**또는 단축키**:
- Windows: **Ctrl + Shift + O**
- Mac: **Cmd + Shift + O**

### 3-2. 다이어그램 생성하기

**방법 1: Model 패널 사용 (Model 패널이 보이는 경우)**

1. 좌측 "Model Overview" 패널 확인:
   ```
   mydb
   └─ Physical Schemas
      └─ nallijaku_prod_db
         └─ Tables (13)
   ```

2. **nallijaku_prod_db** 우클릭
3. 메뉴에서 **Add Diagram** 선택
4. 새 다이어그램이 생성됩니다

**방법 2: 메뉴 사용 (더 쉬움!)**

1. 상단 메뉴에서 **Model** 클릭
2. **Add Diagram** 선택
3. 새 다이어그램 탭이 열립니다: "EER Diagram"

### 3-3. 테이블을 다이어그램에 추가

**중요**: 다이어그램을 생성해도 테이블은 자동으로 추가되지 않습니다!

**방법 1: Catalog 패널 사용 (추천)**

1. 좌측 "Catalog" 패널 확인
   - 안 보이면: **View** → **Panels** → **Show Panel** → **Catalog**
   
2. Catalog 패널 구조:
   ```
   mydb
   └─ nallijaku_prod_db
      └─ Tables
         ├─ cart_item
         ├─ category
         ├─ education_inquiry
         └─ ... (13개 테이블)
   ```

3. **Tables** 폴더 클릭하여 확장

4. 모든 테이블 선택:
   - 첫 번째 테이블 클릭
   - **Shift** 키를 누른 채로 마지막 테이블 클릭
   - 또는 **Ctrl+A**로 전체 선택

5. 선택한 테이블들을 **드래그**하여 중앙 캔버스(EER Diagram)에 **드롭**

6. 모든 테이블과 관계선이 자동으로 표시됩니다!

**방법 2: 메뉴 사용**

1. 다이어그램 캔버스에서 우클릭
2. **Add Figure** → **Add Table** 선택
3. 드롭다운에서 테이블 선택
4. 필요한 테이블마다 반복 (비추천 - 너무 오래 걸림)

**방법 3: 툴바 사용**

1. 좌측 세로 툴바에서 "Table" 아이콘 (사각형 모양) 클릭
2. 캔버스에 클릭
3. 팝업에서 기존 테이블 선택
4. 필요한 테이블마다 반복

### 3-4. ERD 화면 확인

1. 모든 테이블이 캔버스에 배치되어 있습니다
2. 테이블 간 관계선(Foreign Key)이 자동으로 표시됩니다
3. 이제 편집 가능합니다!

**패널이 안 보이는 경우 체크리스트**:
- [ ] Model Overview 패널: **View** → **Panels** → **Model Overview**
- [ ] Catalog 패널: **View** → **Panels** → **Catalog**
- [ ] Properties 패널: **View** → **Panels** → **Properties**

### 3-5. 테이블 배치 정리

**수동 정리**:
1. 테이블을 클릭하고 드래그하여 원하는 위치로 이동
2. 관련된 테이블끼리 그룹화
3. 관계선이 겹치지 않도록 배치

**자동 정리**:
1. 상단 메뉴에서 **Arrange** 클릭
2. 다음 중 선택:
   - **Circular**: 원형 배치
   - **Hierarchical**: 계층형 배치
   - **Grid**: 격자형 배치

**추천 배치**:
```
┌─────────────────────────────────────────┐
│ 사용자 영역 (왼쪽 상단)                  │
│ - user                                  │
│ - refresh_token                         │
│ - instructor                            │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│ 학습자료 영역 (중앙)                     │
│ - category                              │
│ - learning_materials                    │
│ - cart_item                             │
│ - lesson                                │
│ - lesson_learning_materials             │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│ 강사 영역 (오른쪽)                       │
│ - instructor_courses                    │
│ - instructor_class_groups               │
│ - instructor_class_group_courses        │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│ 문의 영역 (하단)                         │
│ - education_inquiry                     │
│ - partner_application                   │
└─────────────────────────────────────────┘
```

### 3-6. 줌 조정

1. 상단 툴바에서 줌 레벨 조정:
   - **+** 버튼: 확대
   - **-** 버튼: 축소
   - **100%** 버튼: 원래 크기
   - **Fit**: 전체 보기

### 3-7. 테이블 상세 정보 확인

1. 테이블을 더블클릭
2. "Table" 편집 창이 열립니다
3. 탭별 정보:
   - **Columns**: 컬럼 목록 및 속성
   - **Indexes**: 인덱스 정보
   - **Foreign Keys**: 외래키 관계
   - **Triggers**: 트리거 (있다면)
   - **Options**: 테이블 옵션

### 3-8. 관계선 스타일 변경

1. 관계선을 클릭
2. 우측 Properties 패널에서 스타일 변경:
   - **Line Style**: Solid, Dashed 등
   - **Caption**: 관계 이름 표시
   - **Cardinality**: 1:N, N:M 표시

---

## 💾 4단계: ERD 저장

### 4-1. 모델 파일 저장

1. 상단 메뉴에서 **File** 클릭
2. **Save Model As...** 선택
3. 저장 위치 선택:
   ```
   폴더: C:\Users\82105\OneDrive\바탕 화면\nallijaku\nalijaku\backend\architecture
   파일명: nallijaku-erd.mwb
   ```
4. **저장** 클릭

### 4-2. 이미지로 내보내기 (PNG)

1. 상단 메뉴에서 **File** 클릭
2. **Export** → **Export as PNG...** 선택
3. 저장 옵션 설정:
   ```
   폴더: backend\architecture
   파일명: nallijaku-erd.png
   
   Options:
   ☑ Include grid
   ☐ Include page borders
   Resolution: 300 DPI (고해상도)
   ```
4. **Save** 클릭

### 4-3. PDF로 내보내기 (선택사항)

1. 상단 메뉴에서 **File** 클릭
2. **Export** → **Export as PDF...** 선택
3. 저장:
   ```
   파일명: nallijaku-erd.pdf
   ```

### 4-4. SQL 스크립트 생성 (선택사항)

1. 상단 메뉴에서 **File** 클릭
2. **Export** → **Forward Engineer SQL CREATE Script...** 선택
3. 마법사를 따라 SQL 파일 생성

---

## 🔍 5단계: ERD 검증

### 5-1. 테이블 개수 확인

좌측 "Model" 패널에서 확인:
```
Physical Schemas
└─ nallijaku_prod_db
   └─ Tables (13)
      ├─ cart_item
      ├─ category
      ├─ education_inquiry
      ├─ instructor
      ├─ instructor_class_group_courses
      ├─ instructor_class_groups
      ├─ instructor_courses
      ├─ learning_materials
      ├─ lesson
      ├─ lesson_learning_materials
      ├─ partner_application
      ├─ refresh_token
      └─ user
```

### 5-2. 관계 확인

주요 관계가 표시되는지 확인:
- user → instructor (1:N)
- user → cart_item (1:N)
- user → refresh_token (1:N)
- category → category (1:N, self-reference)
- category → learning_materials (1:N)
- learning_materials → cart_item (1:N)
- instructor → instructor_courses (1:N)
- instructor → instructor_class_groups (1:N)

### 5-3. 컬럼 확인

주요 테이블의 컬럼 확인:
- **learning_materials**: `display_order` 컬럼이 있는지 확인
- **category**: `parent_id` 컬럼이 있는지 확인
- **instructor**: `user_id` 컬럼이 있는지 확인

---

## ⚠️ 문제 해결

### 연결 실패

**증상**: "Cannot connect to database server"

**해결**:
1. SSH 키 파일 경로 확인
2. 서버 IP 주소 확인 (13.209.55.84)
3. 방화벽 확인
4. 서버가 실행 중인지 확인

### SSH 키 인식 안 됨

**증상**: "SSH authentication failed"

**해결**:
1. 키 파일 권한 확인
2. OpenSSH 형식인지 확인 (PuTTY 형식이면 변환 필요)
3. 키 파일 경로에 한글이 없는지 확인

### 테이블이 안 보임

**증상**: "No tables found"

**해결**:
1. 올바른 스키마 선택했는지 확인 (nallijaku_prod_db)
2. 사용자 권한 확인
3. 테이블이 실제로 존재하는지 확인

### 관계선이 안 보임

**증상**: Foreign Key 관계가 표시되지 않음

**해결**:
1. 테이블 더블클릭 → Foreign Keys 탭 확인
2. View → Show Relationship Lines 확인
3. 실제 DB에 Foreign Key가 설정되어 있는지 확인

---

## 📝 추가 팁

### 레이어 사용

1. 좌측 "Layers" 패널에서 레이어 생성
2. 테이블을 레이어별로 그룹화
3. 레이어 표시/숨김으로 복잡도 관리

### 노트 추가

1. 좌측 툴바에서 "Note" 아이콘 클릭
2. 캔버스에 클릭하여 노트 추가
3. 설명이나 주석 작성

### 색상 변경

1. 테이블 우클릭
2. "Edit Table..." 선택
3. "Color" 탭에서 색상 선택
4. 관련 테이블끼리 같은 색상 사용

---

## ✅ 완료 체크리스트

- [ ] MySQL Workbench 연결 설정 완료
- [ ] Reverse Engineering 성공
- [ ] 모든 테이블(13개) 표시됨
- [ ] Foreign Key 관계선 표시됨
- [ ] 테이블 배치 정리 완료
- [ ] .mwb 파일로 저장 완료
- [ ] PNG 이미지로 내보내기 완료
- [ ] display_order 컬럼 확인 완료

---

**작성일**: 2026-01-19
**소요 시간**: 약 10-15분
