ㅍ# 프론트엔드 카테고리 수정 가이드

## 문제 상황
- ✅ 백엔드 API는 정상 작동 중 (5개 카테고리 반환)
- ❌ 프론트엔드에서 "전체", "drone"만 표시됨
- ❌ 관리자 페이지 강좌 추가에서도 "drone"만 표시됨

## 원인
프론트엔드가 `/api/resources/categories` API를 호출하지 않고 있음

## 해결 방법

### 1. 일반 사용자 페이지 (학습자료실)

**파일 위치:** `nallijaku.com/resources` 페이지

**현재 코드 (추정):**
```typescript
// ❌ 잘못된 방법 - 하드코딩
const categories = ['전체', '진로', '항공법', ...];

// 또는
// ❌ 잘못된 방법 - DB 데이터에서 추출
const materials = await fetch('/api/resources');
const categories = [...new Set(materials.map(m => m.category))];
```

**수정 코드:**
```typescript
const [categories, setCategories] = useState<string[]>([]);

useEffect(() => {
  // ✅ 올바른 방법 - 카테고리 전용 API 호출
  fetch('https://api.nallijaku.com/api/resources/categories')
    .then(res => res.json())
    .then(data => {
      if (data.success) {
        setCategories(data.data); // ["전체","창업","드론","AI","환경"]
      }
    })
    .catch(error => console.error('카테고리 로드 실패:', error));
}, []);

// UI 렌더링
<div className={styles.topicList}>
  {categories.map(category => (
    <p 
      key={category}
      className={`${styles.topicItem} ${selectedCategory === category ? styles.selected : ''}`}
      onClick={() => handleCategoryClick(category)}
    >
      {category}
    </p>
  ))}
</div>
```

### 2. 관리자 페이지 (강좌 추가)

**파일 위치:** `nallijaku.com/admin` → 강의관리 → 강좌 추가

**현재 코드 (추정):**
```typescript
// ❌ 잘못된 방법 - DB 데이터에서 추출
const materials = await fetch('/api/resources');
const categories = [...new Set(materials.map(m => m.category))];
```

**수정 코드:**
```typescript
const [categories, setCategories] = useState<string[]>([]);

useEffect(() => {
  // ✅ 올바른 방법 - 카테고리 전용 API 호출
  const token = localStorage.getItem('token'); // 또는 다른 방식으로 토큰 가져오기
  
  fetch('https://api.nallijaku.com/api/resources/categories', {
    headers: {
      'Authorization': `Bearer ${token}` // 필요시
    }
  })
    .then(res => res.json())
    .then(data => {
      if (data.success) {
        // "전체"는 필터링용이므로 제외
        const categoriesForCreate = data.data.filter(c => c !== '전체');
        setCategories(categoriesForCreate); // ["창업","드론","AI","환경"]
      }
    })
    .catch(error => console.error('카테고리 로드 실패:', error));
}, []);

// 드롭다운 렌더링
<select 
  name="category" 
  value={formData.category}
  onChange={handleChange}
  required
>
  <option value="">카테고리 선택</option>
  {categories.map(category => (
    <option key={category} value={category}>
      {category}
    </option>
  ))}
</select>
```

### 3. 학습자료 등록 폼 전체 예시

```typescript
const [formData, setFormData] = useState({
  category: '',
  title: '',
  subtitle: '',
  description: '',
  instructor: '',
  price: 0,
  duration: '',
  level: '초급'
});
const [imageFile, setImageFile] = useState<File | null>(null);
const [categories, setCategories] = useState<string[]>([]);

// 카테고리 로드
useEffect(() => {
  fetch('https://api.nallijaku.com/api/resources/categories')
    .then(res => res.json())
    .then(data => {
      if (data.success) {
        const categoriesForCreate = data.data.filter(c => c !== '전체');
        setCategories(categoriesForCreate);
      }
    });
}, []);

// 폼 제출
const handleSubmit = async (e: FormEvent) => {
  e.preventDefault();
  
  if (!imageFile) {
    alert('이미지를 선택해주세요.');
    return;
  }
  
  const formDataToSend = new FormData();
  formDataToSend.append('file', imageFile);
  formDataToSend.append('category', formData.category);
  formDataToSend.append('title', formData.title);
  formDataToSend.append('subtitle', formData.subtitle);
  formDataToSend.append('description', formData.description);
  formDataToSend.append('instructor', formData.instructor);
  formDataToSend.append('price', formData.price.toString());
  formDataToSend.append('duration', formData.duration);
  formDataToSend.append('level', formData.level);
  
  try {
    const token = localStorage.getItem('token');
    const response = await fetch('https://api.nallijaku.com/api/resources', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      },
      body: formDataToSend
    });
    
    const result = await response.json();
    
    if (result.success) {
      alert('학습자료가 등록되었습니다.');
      // 폼 초기화 또는 페이지 이동
    } else {
      alert('등록 실패: ' + result.message);
    }
  } catch (error) {
    console.error('등록 중 오류:', error);
    alert('등록 중 오류가 발생했습니다.');
  }
};
```

## API 테스트

### 브라우저 콘솔에서 테스트
```javascript
// 카테고리 API 테스트
fetch('https://api.nallijaku.com/api/resources/categories')
  .then(res => res.json())
  .then(data => console.log(data));

// 예상 결과:
// {
//   "success": true,
//   "message": "카테고리 목록 조회 성공",
//   "data": ["전체", "창업", "드론", "AI", "환경"],
//   "count": 5
// }
```

### curl 테스트
```bash
curl https://api.nallijaku.com/api/resources/categories
```

## 주의사항

### 1. 브라우저 캐시
수정 후에도 이전 데이터가 보일 수 있습니다:
- **Ctrl + Shift + R** (Windows/Linux) 또는 **Cmd + Shift + R** (Mac): 강력 새로고침
- **Ctrl + Shift + Delete**: 캐시 삭제
- **시크릿 모드**로 테스트

### 2. API 응답 확인
개발자 도구(F12) → Network 탭에서:
- `/api/resources/categories` 요청 확인
- 응답이 5개 카테고리를 반환하는지 확인
- 상태 코드가 200인지 확인

### 3. 카테고리 값
- API는 **한글 표시명**을 반환: "전체", "창업", "드론", "AI", "환경"
- 백엔드는 자동으로 Enum으로 변환하므로 한글 그대로 전송
- "전체"는 필터링용이므로 **강좌 등록 시에는 제외**

### 4. CORS
백엔드에서 이미 CORS 설정 완료:
```java
@CrossOrigin(origins = {
  "http://localhost:3000", 
  "https://nallijaku.com", 
  "https://www.nallijaku.com"
})
```

## 체크리스트

### 일반 사용자 페이지
- [ ] `/api/resources/categories` API 호출 추가
- [ ] 하드코딩된 카테고리 제거
- [ ] 카테고리 클릭 시 필터링 동작 확인
- [ ] 브라우저 캐시 클리어 후 테스트

### 관리자 페이지
- [ ] `/api/resources/categories` API 호출 추가
- [ ] "전체" 카테고리 제외 처리
- [ ] 드롭다운에 4개 카테고리 표시 확인
- [ ] 학습자료 등록 테스트
- [ ] 등록 후 목록에서 카테고리 확인

## 문제 해결

### Q: API는 5개를 반환하는데 화면에는 2개만 표시
**A**: 프론트엔드 코드가 API를 호출하지 않고 있습니다. 위의 수정 코드를 적용하세요.

### Q: 수정했는데도 여전히 2개만 표시
**A**: 브라우저 캐시 문제입니다. Ctrl+Shift+R로 강력 새로고침하세요.

### Q: 관리자 페이지에서 카테고리 선택 후 등록이 안 됨
**A**: 
1. 개발자 도구 → Network 탭에서 요청 확인
2. category 값이 한글로 전송되는지 확인
3. 응답 에러 메시지 확인

## 백엔드 상태

✅ **백엔드는 정상 작동 중**
- `/api/resources/categories` API 정상
- 카테고리 Enum 정상
- 학습자료 등록 API 정상

**백엔드에서 수정할 사항 없음. 프론트엔드만 수정하면 됩니다.**

## 연락처
백엔드 관련 문의: 백엔드 개발자
프론트엔드 수정: 프론트엔드 개발자
