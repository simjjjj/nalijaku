# 관리자 사용자 관리 API 가이드

## 📋 개요

관리자 페이지에서 사용자를 관리할 수 있는 API입니다.

**Base URL**: `https://api.nallijaku.com/api/admin/users`

---

## 🔐 사용자 역할 (Role)

| 역할 | 코드 | 설명 |
|------|------|------|
| 학생 | STUDENT | 학생 |
| 교사 | TEACHER | 교사/선생님 |
| 드론강사 | INSTRUCTOR | 드론 강사 |
| 일반인 | GENERAL | 일반인 |
| 관리자 | ADMIN | 관리자 |

---

## 📡 API 목록

### 1. 전체 사용자 목록 조회

**GET** `/api/admin/users`

전체 사용자 목록을 조회합니다. 역할별 필터링 및 키워드 검색을 지원합니다.

#### Query Parameters
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| role | String | ❌ | 역할별 필터링 (STUDENT, TEACHER, INSTRUCTOR, GENERAL, ADMIN) |
| keyword | String | ❌ | 검색 키워드 (사용자명, 이메일, 소속 검색) |

#### 요청 예시
```bash
# 전체 사용자 조회
curl https://api.nallijaku.com/api/admin/users

# 학생만 조회
curl https://api.nallijaku.com/api/admin/users?role=STUDENT

# 키워드 검색
curl https://api.nallijaku.com/api/admin/users?keyword=서울
```

#### 응답 예시
```json
{
  "success": true,
  "message": "사용자 목록 조회 성공",
  "data": {
    "users": [
      {
        "id": 1,
        "username": "hong123",
        "email": "hong@example.com",
        "organization": "서울초등학교",
        "role": "TEACHER",
        "roleDescription": "교사",
        "phone": "01012345678",
        "droneExperience": true,
        "termsAgreed": true,
        "emailVerified": true,
        "accountLocked": false,
        "accountEnabled": true,
        "lastLoginAt": "2025-12-03T10:30:00",
        "createdAt": "2025-11-01T09:00:00",
        "updatedAt": "2025-12-03T10:30:00"
      },
      {
        "id": 2,
        "username": "kim456",
        "email": "kim@example.com",
        "organization": "부산중학교",
        "role": "STUDENT",
        "roleDescription": "학생",
        "phone": "01098765432",
        "droneExperience": false,
        "termsAgreed": true,
        "emailVerified": false,
        "accountLocked": false,
        "accountEnabled": true,
        "lastLoginAt": null,
        "createdAt": "2025-11-15T14:20:00",
        "updatedAt": "2025-11-15T14:20:00"
      }
    ],
    "total": 2
  }
}
```

---

### 2. 특정 사용자 상세 조회

**GET** `/api/admin/users/{id}`

특정 사용자의 상세 정보를 조회합니다.

#### Path Parameters
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| id | Long | ✅ | 사용자 ID |

#### 요청 예시
```bash
curl https://api.nallijaku.com/api/admin/users/1
```

#### 응답 예시
```json
{
  "success": true,
  "message": "사용자 조회 성공",
  "data": {
    "id": 1,
    "username": "hong123",
    "email": "hong@example.com",
    "organization": "서울초등학교",
    "role": "TEACHER",
    "roleDescription": "교사",
    "phone": "01012345678",
    "droneExperience": true,
    "termsAgreed": true,
    "emailVerified": true,
    "accountLocked": false,
    "accountEnabled": true,
    "lastLoginAt": "2025-12-03T10:30:00",
    "createdAt": "2025-11-01T09:00:00",
    "updatedAt": "2025-12-03T10:30:00"
  }
}
```

---

### 3. 사용자 계정 활성화/비활성화

**PATCH** `/api/admin/users/{id}/status`

사용자 계정을 활성화하거나 비활성화합니다.

#### Path Parameters
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| id | Long | ✅ | 사용자 ID |

#### Query Parameters
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| enabled | Boolean | ✅ | true: 활성화, false: 비활성화 |

#### 요청 예시
```bash
# 계정 비활성화
curl -X PATCH "https://api.nallijaku.com/api/admin/users/1/status?enabled=false"

# 계정 활성화
curl -X PATCH "https://api.nallijaku.com/api/admin/users/1/status?enabled=true"
```

#### 응답 예시
```json
{
  "success": true,
  "message": "계정이 비활성화되었습니다.",
  "data": {
    "id": 1,
    "username": "hong123",
    "accountEnabled": false,
    ...
  }
}
```

---

### 4. 사용자 계정 잠금/해제

**PATCH** `/api/admin/users/{id}/lock`

사용자 계정을 잠그거나 잠금을 해제합니다.

#### Path Parameters
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| id | Long | ✅ | 사용자 ID |

#### Query Parameters
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| locked | Boolean | ✅ | true: 잠금, false: 잠금 해제 |

#### 요청 예시
```bash
# 계정 잠금
curl -X PATCH "https://api.nallijaku.com/api/admin/users/1/lock?locked=true"

# 잠금 해제
curl -X PATCH "https://api.nallijaku.com/api/admin/users/1/lock?locked=false"
```

#### 응답 예시
```json
{
  "success": true,
  "message": "계정이 잠금되었습니다.",
  "data": {
    "id": 1,
    "username": "hong123",
    "accountLocked": true,
    ...
  }
}
```

---

### 5. 사용자 역할 변경

**PATCH** `/api/admin/users/{id}/role`

사용자의 역할을 변경합니다.

#### Path Parameters
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| id | Long | ✅ | 사용자 ID |

#### Query Parameters
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| role | String | ✅ | 변경할 역할 (STUDENT, TEACHER, INSTRUCTOR, GENERAL, ADMIN) |

#### 요청 예시
```bash
# 교사로 변경
curl -X PATCH "https://api.nallijaku.com/api/admin/users/1/role?role=TEACHER"

# 관리자로 변경
curl -X PATCH "https://api.nallijaku.com/api/admin/users/1/role?role=ADMIN"
```

#### 응답 예시
```json
{
  "success": true,
  "message": "사용자 역할이 변경되었습니다.",
  "data": {
    "id": 1,
    "username": "hong123",
    "role": "TEACHER",
    "roleDescription": "교사",
    ...
  }
}
```

---

### 6. 사용자 삭제

**DELETE** `/api/admin/users/{id}`

사용자를 삭제합니다. (관리자 계정은 삭제 불가)

#### Path Parameters
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| id | Long | ✅ | 사용자 ID |

#### 요청 예시
```bash
curl -X DELETE https://api.nallijaku.com/api/admin/users/1
```

#### 응답 예시
```json
{
  "success": true,
  "message": "사용자가 삭제되었습니다.",
  "data": null
}
```

#### 에러 응답 (관리자 삭제 시도)
```json
{
  "success": false,
  "message": "관리자 계정은 삭제할 수 없습니다.",
  "data": null
}
```

---

### 7. 사용자 통계 조회

**GET** `/api/admin/users/stats`

사용자 통계 정보를 조회합니다.

#### 요청 예시
```bash
curl https://api.nallijaku.com/api/admin/users/stats
```

#### 응답 예시
```json
{
  "success": true,
  "message": "사용자 통계 조회 성공",
  "data": {
    "total": 150,
    "students": 80,
    "teachers": 45,
    "instructors": 15,
    "general": 8,
    "admins": 2,
    "active": 145,
    "locked": 3,
    "emailVerified": 120
  }
}
```

---

## 💻 프론트엔드 사용 예시

### React 예시

```javascript
// 전체 사용자 조회
const fetchAllUsers = async () => {
  const response = await fetch('https://api.nallijaku.com/api/admin/users');
  const result = await response.json();
  
  if (result.success) {
    setUsers(result.data.users);
    setTotal(result.data.total);
  }
};

// 역할별 필터링
const fetchUsersByRole = async (role) => {
  const response = await fetch(`https://api.nallijaku.com/api/admin/users?role=${role}`);
  const result = await response.json();
  
  if (result.success) {
    setUsers(result.data.users);
  }
};

// 키워드 검색
const searchUsers = async (keyword) => {
  const response = await fetch(`https://api.nallijaku.com/api/admin/users?keyword=${keyword}`);
  const result = await response.json();
  
  if (result.success) {
    setUsers(result.data.users);
  }
};

// 계정 활성화/비활성화
const toggleUserStatus = async (userId, enabled) => {
  const response = await fetch(
    `https://api.nallijaku.com/api/admin/users/${userId}/status?enabled=${enabled}`,
    { method: 'PATCH' }
  );
  const result = await response.json();
  
  if (result.success) {
    alert(result.message);
    fetchAllUsers(); // 목록 새로고침
  }
};

// 계정 잠금/해제
const toggleUserLock = async (userId, locked) => {
  const response = await fetch(
    `https://api.nallijaku.com/api/admin/users/${userId}/lock?locked=${locked}`,
    { method: 'PATCH' }
  );
  const result = await response.json();
  
  if (result.success) {
    alert(result.message);
    fetchAllUsers();
  }
};

// 역할 변경
const changeUserRole = async (userId, role) => {
  const response = await fetch(
    `https://api.nallijaku.com/api/admin/users/${userId}/role?role=${role}`,
    { method: 'PATCH' }
  );
  const result = await response.json();
  
  if (result.success) {
    alert(result.message);
    fetchAllUsers();
  }
};

// 사용자 삭제
const deleteUser = async (userId) => {
  if (!confirm('정말 삭제하시겠습니까?')) return;
  
  const response = await fetch(
    `https://api.nallijaku.com/api/admin/users/${userId}`,
    { method: 'DELETE' }
  );
  const result = await response.json();
  
  if (result.success) {
    alert(result.message);
    fetchAllUsers();
  } else {
    alert(result.message);
  }
};

// 통계 조회
const fetchStats = async () => {
  const response = await fetch('https://api.nallijaku.com/api/admin/users/stats');
  const result = await response.json();
  
  if (result.success) {
    setStats(result.data);
  }
};
```

---

## 📊 사용자 테이블 UI 예시

```jsx
<table>
  <thead>
    <tr>
      <th>ID</th>
      <th>사용자명</th>
      <th>이메일</th>
      <th>소속</th>
      <th>역할</th>
      <th>연락처</th>
      <th>상태</th>
      <th>가입일</th>
      <th>관리</th>
    </tr>
  </thead>
  <tbody>
    {users.map(user => (
      <tr key={user.id}>
        <td>{user.id}</td>
        <td>{user.username}</td>
        <td>{user.email}</td>
        <td>{user.organization}</td>
        <td>{user.roleDescription}</td>
        <td>{user.phone}</td>
        <td>
          {user.accountEnabled ? '활성' : '비활성'}
          {user.accountLocked && ' (잠금)'}
        </td>
        <td>{new Date(user.createdAt).toLocaleDateString()}</td>
        <td>
          <button onClick={() => toggleUserStatus(user.id, !user.accountEnabled)}>
            {user.accountEnabled ? '비활성화' : '활성화'}
          </button>
          <button onClick={() => toggleUserLock(user.id, !user.accountLocked)}>
            {user.accountLocked ? '잠금해제' : '잠금'}
          </button>
          <button onClick={() => deleteUser(user.id)}>삭제</button>
        </td>
      </tr>
    ))}
  </tbody>
</table>
```

---

## ⚠️ 주의사항

1. **관리자 권한 필요**: 이 API는 관리자만 사용할 수 있습니다.
2. **관리자 계정 보호**: 관리자 계정은 삭제할 수 없습니다.
3. **비밀번호 미포함**: 응답에 비밀번호는 포함되지 않습니다.
4. **CORS 설정**: localhost:3000, nallijaku.com, www.nallijaku.com에서 접근 가능합니다.

---

## 🚀 배포 정보

- **배포 일시**: 2025-12-03
- **서버**: https://api.nallijaku.com
- **상태**: ✅ 준비 완료 (빌드 및 배포 필요)

---

## 📝 다음 단계

1. 빌드 및 배포
2. 프론트엔드에서 API 테스트
3. 필요 시 추가 기능 구현
