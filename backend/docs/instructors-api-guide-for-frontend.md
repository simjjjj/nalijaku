# 강사소개 API 가이드 (프론트엔드용)

## 🚀 배포 완료!

강사소개 API가 운영 서버에 배포되었습니다.
- **Base URL**: `https://api.nallijaku.com`
- **배포일**: 2025-11-28
- **초기 데이터**: 4명의 강사 정보

---

## 📡 API 엔드포인트

### 1. 전체 강사 목록 조회
```
GET https://api.nallijaku.com/api/instructors
```

**응답 예시**:
```json
[
  {
    "id": 1,
    "name": "이동연",
    "region": "수원",
    "subtitle": "코딩으로 배우는 드론",
    "imageUrl": "/강사소개/dongyeon.jpeg",
    "isFeatured": false
  },
  {
    "id": 2,
    "name": "유한상",
    "region": "충북",
    "subtitle": "대한드론협회 주강사 출신",
    "imageUrl": "/강사소개/hansang.png",
    "isFeatured": false
  },
  {
    "id": 3,
    "name": "임승원",
    "region": "서울",
    "subtitle": "드론으로 세상을 열다",
    "imageUrl": "/강사소개/seungwon.png",
    "isFeatured": false
  },
  {
    "id": 4,
    "name": "이민상",
    "region": "경남",
    "subtitle": "드론운용병 출신 강사",
    "imageUrl": "/강사소개/minsang.png",
    "isFeatured": true
  }
]
```

---

### 2. 지역별 강사 조회
```
GET https://api.nallijaku.com/api/instructors?region=서울
```

**쿼리 파라미터**:
- `region`: 지역명 (예: "서울", "수원", "충북", "경남", "전체")

**응답**: 해당 지역 강사 배열 (형식은 위와 동일)

---

### 3. Featured 강사 조회 (배너용)
```
GET https://api.nallijaku.com/api/instructors/featured
```

**응답 예시**:
```json
{
  "id": 4,
  "name": "이민상",
  "region": "경남",
  "subtitle": "드론운용병 출신 강사",
  "imageUrl": "/강사소개/minsang.png",
  "isFeatured": true
}
```

**참고**: Featured 강사가 없으면 `204 No Content` 반환

---

### 4. 강사 상세 정보 조회
```
GET https://api.nallijaku.com/api/instructors/{id}
```

**응답 예시**:
```json
{
  "id": 4,
  "name": "이민상",
  "region": "경남",
  "subtitle": "드론운용병 출신 강사",
  "imageUrl": "/강사소개/minsang.png",
  "profileDescription": "대한민국 공군 드론운용병 출신으로 실전 경험을 바탕으로 한 체계적인 드론 교육을 제공합니다.",
  "curriculum": null,
  "education": [
    {
      "school": "한국항공대학교",
      "major": "항공운항학",
      "degree": "학사",
      "graduationYear": 2018
    },
    {
      "school": "서울대학교",
      "major": "항공우주공학",
      "degree": "석사",
      "graduationYear": 2020
    }
  ],
  "certificates": [
    {
      "name": "초경량비행장치 조종자 증명(멀티콥터)",
      "issuer": "국토교통부",
      "issueDate": "2019-03"
    },
    {
      "name": "드론 교관 자격증",
      "issuer": "한국드론협회",
      "issueDate": "2020-06"
    },
    {
      "name": "항공무선통신사",
      "issuer": "과학기술정보통신부",
      "issueDate": "2019-08"
    }
  ],
  "experience": [
    {
      "company": "대한민국 공군",
      "position": "드론운용병",
      "startDate": "2016-01",
      "endDate": "2018-12",
      "description": "군용 드론 운용 및 정찰 임무 수행"
    },
    {
      "company": "날리자쿠 드론교육원",
      "position": "수석 강사",
      "startDate": "2021-03",
      "endDate": "현재",
      "description": "드론 조종 교육 및 커리큘럼 개발"
    },
    {
      "company": "SKY드론아카데미",
      "position": "전임 강사",
      "startDate": "2019-01",
      "endDate": "2021-02",
      "description": "초중급 드론 조종 교육"
    }
  ],
  "awards": [
    {
      "name": "대한민국 드론 대회 1위",
      "issuer": "한국드론협회",
      "awardDate": "2020-11",
      "description": "레이싱 드론 부문"
    },
    {
      "name": "우수 교관상",
      "issuer": "국토교통부",
      "awardDate": "2022-12",
      "description": "드론 교육 발전 공로"
    },
    {
      "name": "국방부 장관 표창",
      "issuer": "국방부",
      "awardDate": "2018-11",
      "description": "드론 운용 우수 성과"
    }
  ],
  "isFeatured": true
}
```

**응답 필드 설명**:
- `education`: 학력 정보 배열
  - `school`: 학교명
  - `major`: 전공
  - `degree`: 학위 (학사, 석사, 박사 등)
  - `graduationYear`: 졸업년도
- `certificates`: 자격증 정보 배열
  - `name`: 자격증명
  - `issuer`: 발급기관
  - `issueDate`: 취득일 (YYYY-MM 형식)
- `experience`: 경력 정보 배열
  - `company`: 회사/기관명
  - `position`: 직책
  - `startDate`: 시작일 (YYYY-MM 형식)
  - `endDate`: 종료일 (YYYY-MM 형식 또는 "현재")
  - `description`: 업무 설명
- `awards`: 수상 정보 배열
  - `name`: 수상명
  - `issuer`: 수여기관
  - `awardDate`: 수상일 (YYYY-MM 형식)
  - `description`: 수상 설명

**참고**: 
- 데이터가 없는 경우 빈 배열 `[]` 반환
- `profileDescription`, `curriculum`은 TEXT 형식

---

## 🖼️ 이미지 URL 처리

### 방법 1: 직접 URL 조합 (권장)
```javascript
const API_BASE_URL = 'https://api.nallijaku.com';

// 강사 데이터를 받은 후
const fullImageUrl = `${API_BASE_URL}${instructor.imageUrl}`;
// 결과: https://api.nallijaku.com/강사소개/dongyeon.jpeg
```

### 방법 2: Next.js Image 컴포넌트 사용
```jsx
import Image from 'next/image';

<Image 
  src={`https://api.nallijaku.com${instructor.imageUrl}`}
  alt={instructor.name}
  width={200}
  height={200}
/>
```

---

## � 사관리자 API (CRUD)

### 5. 강사 등록
```
POST /api/instructors
Content-Type: multipart/form-data
```

**요청 필드**:
- `name` (string, 필수): 강사 이름
- `region` (string, 필수): 지역
- `subtitle` (string, 필수): 부제목
- `image` (file, 필수): 프로필 이미지
- `profileDescription` (string, 선택): 프로필 설명
- `curriculum` (string, 선택): 커리큘럼
- `education` (string, 선택): 학력 정보 (JSON 문자열)
- `certificates` (string, 선택): 자격증 정보 (JSON 문자열)
- `experience` (string, 선택): 경력 정보 (JSON 문자열)
- `awards` (string, 선택): 수상 정보 (JSON 문자열)
- `isFeatured` (boolean, 선택): Featured 여부 (기본값: false)

**응답 예시**:
```json
{
  "success": true,
  "message": "강사가 등록되었습니다.",
  "data": {
    "id": 5,
    "name": "김철수",
    "region": "서울",
    "subtitle": "드론 전문가",
    "imageUrl": "/강사소개/cheolsu.jpg",
    ...
  }
}
```

---

### 6. 강사 정보 수정
```
PUT /api/instructors/{id}
Content-Type: multipart/form-data
```

**요청 필드**: 등록과 동일 (image는 선택)

**응답 예시**:
```json
{
  "success": true,
  "message": "강사 정보가 수정되었습니다.",
  "data": { ... }
}
```

---

### 7. 강사 삭제
```
DELETE /api/instructors/{id}
```

**응답 예시**:
```json
{
  "success": true,
  "message": "강사가 삭제되었습니다.",
  "data": null
}
```

---

## 💻 사용 예시 코드

### React/Next.js - 전체 강사 목록
```javascript
const [instructors, setInstructors] = useState([]);

useEffect(() => {
  fetch('https://api.nallijaku.com/api/instructors')
    .then(res => res.json())
    .then(data => setInstructors(data))
    .catch(err => console.error('강사 목록 조회 실패:', err));
}, []);
```

### React/Next.js - 지역별 필터링
```javascript
const [region, setRegion] = useState('전체');
const [instructors, setInstructors] = useState([]);

useEffect(() => {
  const url = region === '전체' 
    ? 'https://api.nallijaku.com/api/instructors'
    : `https://api.nallijaku.com/api/instructors?region=${region}`;
    
  fetch(url)
    .then(res => res.json())
    .then(data => setInstructors(data))
    .catch(err => console.error('강사 조회 실패:', err));
}, [region]);
```

### React/Next.js - Featured 강사 (배너)
```javascript
const [featuredInstructor, setFeaturedInstructor] = useState(null);

useEffect(() => {
  fetch('https://api.nallijaku.com/api/instructors/featured')
    .then(res => {
      if (res.status === 204) return null; // Featured 강사 없음
      return res.json();
    })
    .then(data => setFeaturedInstructor(data))
    .catch(err => console.error('Featured 강사 조회 실패:', err));
}, []);
```

### React/Next.js - 강사 상세 페이지
```javascript
const { id } = useParams(); // 또는 useRouter()
const [instructor, setInstructor] = useState(null);

useEffect(() => {
  fetch(`https://api.nallijaku.com/api/instructors/${id}`)
    .then(res => res.json())
    .then(data => setInstructor(data))
    .catch(err => console.error('강사 상세 조회 실패:', err));
}, [id]);

// 사용 예시
{instructor && (
  <div>
    <h1>{instructor.name}</h1>
    <p>{instructor.profileDescription}</p>
    
    {/* 학력 */}
    <h2>학력</h2>
    {instructor.education.map((edu, index) => (
      <div key={index}>
        <p>{edu.school} - {edu.major} ({edu.degree}, {edu.graduationYear})</p>
      </div>
    ))}
    
    {/* 자격증 */}
    <h2>자격증</h2>
    {instructor.certificates.map((cert, index) => (
      <div key={index}>
        <p>{cert.name} - {cert.issuer} ({cert.issueDate})</p>
      </div>
    ))}
    
    {/* 경력 */}
    <h2>경력</h2>
    {instructor.experience.map((exp, index) => (
      <div key={index}>
        <h3>{exp.company} - {exp.position}</h3>
        <p>{exp.startDate} ~ {exp.endDate}</p>
        <p>{exp.description}</p>
      </div>
    ))}
    
    {/* 수상 */}
    <h2>수상</h2>
    {instructor.awards.map((award, index) => (
      <div key={index}>
        <h3>{award.name}</h3>
        <p>{award.issuer} ({award.awardDate})</p>
        <p>{award.description}</p>
      </div>
    ))}
  </div>
)}
```

---

## 🎨 UI 구현 참고

### 강사 카드 컴포넌트 예시
```jsx
function InstructorCard({ instructor }) {
  return (
    <div className="instructor-card">
      <img 
        src={`https://api.nallijaku.com${instructor.imageUrl}`}
        alt={instructor.name}
      />
      <h3>{instructor.name}</h3>
      <p className="region">{instructor.region}</p>
      <p className="subtitle">{instructor.subtitle}</p>
      {instructor.isFeatured && <span className="badge">추천</span>}
    </div>
  );
}
```

### 지역 필터 예시
```jsx
function RegionFilter({ selectedRegion, onRegionChange }) {
  const regions = ['전체', '서울', '수원', '충북', '경남'];
  
  return (
    <div className="region-filter">
      {regions.map(region => (
        <button
          key={region}
          className={selectedRegion === region ? 'active' : ''}
          onClick={() => onRegionChange(region)}
        >
          {region}
        </button>
      ))}
    </div>
  );
}
```

---

## 📊 현재 데이터

| ID | 이름 | 지역 | 부제목 | Featured |
|----|------|------|--------|----------|
| 1 | 이동연 | 수원 | 코딩으로 배우는 드론 | ❌ |
| 2 | 유한상 | 충북 | 대한드론협회 주강사 출신 | ❌ |
| 3 | 임승원 | 서울 | 드론으로 세상을 열다 | ❌ |
| 4 | 이민상 | 경남 | 드론운용병 출신 강사 | ✅ |

---

## ⚠️ 주의사항

1. **CORS 설정 완료**: 
   - `http://localhost:3000` (개발)
   - `https://nallijaku.com` (운영)
   - `https://www.nallijaku.com` (운영)

2. **이미지 경로**: 
   - API 응답의 `imageUrl`은 `/강사소개/파일명` 형식
   - 반드시 Base URL과 조합해서 사용: `https://api.nallijaku.com/강사소개/파일명`

3. **에러 처리**:
   - 강사를 찾을 수 없는 경우: `404 Not Found`
   - Featured 강사가 없는 경우: `204 No Content`

4. **추후 추가 예정**:
   - `profileDescription`: 강사 프로필 상세 설명
   - `curriculum`: 담당 커리큘럼 정보

---

## 🧪 테스트 방법

### 브라우저에서 직접 테스트
```
https://api.nallijaku.com/api/instructors
https://api.nallijaku.com/api/instructors/featured
https://api.nallijaku.com/api/instructors/1
https://api.nallijaku.com/api/instructors?region=서울
```

### curl로 테스트
```bash
curl https://api.nallijaku.com/api/instructors
curl https://api.nallijaku.com/api/instructors/featured
curl https://api.nallijaku.com/api/instructors/1
```

---

## 📞 문의사항

API 관련 문제나 추가 기능이 필요하면 백엔드 개발자에게 연락주세요!

**배포 완료**: ✅  
**테스트 완료**: ✅  
**문서 작성**: ✅


---

## 💻 관리자 기능 사용 예시

### 강사 등록 예시

```javascript
async function createInstructor(formData) {
  const data = new FormData();
  data.append('name', formData.name);
  data.append('region', formData.region);
  data.append('subtitle', formData.subtitle);
  data.append('image', formData.imageFile); // File 객체
  data.append('profileDescription', formData.profileDescription);
  
  // JSON 배열을 문자열로 변환
  data.append('education', JSON.stringify(formData.education));
  data.append('certificates', JSON.stringify(formData.certificates));
  data.append('experience', JSON.stringify(formData.experience));
  data.append('awards', JSON.stringify(formData.awards));
  data.append('isFeatured', formData.isFeatured);

  const response = await fetch('https://api.nallijaku.com/api/instructors', {
    method: 'POST',
    body: data
  });
  
  return await response.json();
}

// 사용 예시
const formData = {
  name: '김철수',
  region: '서울',
  subtitle: '드론 전문가',
  imageFile: selectedFile,
  profileDescription: '10년 경력의 드론 전문가',
  education: [
    { school: '서울대학교', major: '항공공학', degree: '학사', graduationYear: 2010 }
  ],
  certificates: [
    { name: '드론 조종자 증명', issuer: '국토교통부', issueDate: '2015-03' }
  ],
  experience: [
    { company: '드론교육원', position: '강사', startDate: '2015-01', endDate: '현재', description: '드론 교육' }
  ],
  awards: [],
  isFeatured: false
};

createInstructor(formData).then(result => {
  console.log('등록 성공:', result);
});
```

### 강사 수정 예시

```javascript
async function updateInstructor(id, formData) {
  const data = new FormData();
  data.append('name', formData.name);
  data.append('region', formData.region);
  data.append('subtitle', formData.subtitle);
  
  // 이미지는 선택사항
  if (formData.imageFile) {
    data.append('image', formData.imageFile);
  }
  
  data.append('profileDescription', formData.profileDescription);
  data.append('education', JSON.stringify(formData.education));
  data.append('certificates', JSON.stringify(formData.certificates));
  data.append('experience', JSON.stringify(formData.experience));
  data.append('awards', JSON.stringify(formData.awards));

  const response = await fetch(`https://api.nallijaku.com/api/instructors/${id}`, {
    method: 'PUT',
    body: data
  });
  
  return await response.json();
}
```

### 강사 삭제 예시

```javascript
async function deleteInstructor(id) {
  const response = await fetch(`https://api.nallijaku.com/api/instructors/${id}`, {
    method: 'DELETE'
  });
  
  return await response.json();
}
```

---

## 📊 업데이트 내역

### 2025-11-29 업데이트
- ✅ 강사 상세 프로필 API 추가 (학력, 자격증, 경력, 수상)
- ✅ 강사 등록 API 추가 (POST /api/instructors)
- ✅ 강사 수정 API 추가 (PUT /api/instructors/{id})
- ✅ 강사 삭제 API 추가 (DELETE /api/instructors/{id})
- ✅ 4명 강사 상세 프로필 데이터 입력 완료

### 현재 데이터
- **이동연**: 코딩 드론 전문가, 경기대/한국항공대 출신
- **유한상**: 대한드론협회 주강사 출신, 10년 경력
- **임승원**: 서울대/KAIST 출신, 항공우주연구원 경력
- **이민상**: 공군 드론운용병 출신, Featured 강사
