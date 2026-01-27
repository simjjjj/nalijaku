# 날리자쿠 Git 브랜치 전략

## 팀 구성
- 프론트엔드 개발자 1명
- 백엔드 개발자 1명

## 브랜치 전략 (간소화된 Git Flow)

### 📌 주요 브랜치

```
main (운영)
  ↑
develop (개발)
  ↑
feature/* (기능 개발)
```

### 1. **main** - 운영 브랜치
- 실제 서비스 중인 코드
- 항상 배포 가능한 상태 유지
- 직접 커밋 금지 ❌
- develop에서 PR(Pull Request)로만 병합
- 태그로 버전 관리 (v1.0.0, v1.1.0 등)

### 2. **develop** - 개발 통합 브랜치
- 다음 배포를 위한 개발 코드
- 프론트/백엔드 작업이 통합되는 곳
- 기능 개발 완료 후 여기로 병합
- 테스트 서버 배포용

### 3. **feature/** - 기능 개발 브랜치
- 새로운 기능 개발용
- develop에서 분기
- 작업 완료 후 develop으로 병합

**명명 규칙:**
```
feature/frontend-강사관리페이지
feature/backend-강사API
feature/frontend-로그인
feature/backend-인증시스템
```

### 4. **hotfix/** - 긴급 수정 브랜치 (선택)
- 운영 서버 긴급 버그 수정
- main에서 분기
- 수정 후 main과 develop 둘 다 병합

---

## 🔄 작업 흐름

### 일반적인 기능 개발

```bash
# 1. develop에서 최신 코드 받기
git checkout develop
git pull origin develop

# 2. 기능 브랜치 생성
git checkout -b feature/frontend-강사목록

# 3. 작업 & 커밋
git add .
git commit -m "feat: 강사 목록 페이지 구현"

# 4. 원격 저장소에 푸시
git push origin feature/frontend-강사목록

# 5. GitHub에서 develop으로 PR 생성
# 6. 코드 리뷰 후 병합
# 7. 로컬 브랜치 정리
git checkout develop
git pull origin develop
git branch -d feature/frontend-강사목록
```

### 배포 프로세스

```bash
# 1. develop이 안정화되면 main으로 병합
git checkout main
git pull origin main
git merge develop

# 2. 태그 생성
git tag -a v1.2.0 -m "강사 관리 기능 추가"

# 3. 푸시
git push origin main --tags

# 4. 운영 서버 배포
cd backend/deploy
./deploy.cmd
```

---

## 💡 2명 팀을 위한 실용적 규칙

### ✅ 추천하는 방식

1. **작은 기능은 바로 develop에 커밋**
   - 버그 수정, 문서 수정, 간단한 변경
   - 충돌 가능성이 낮은 작업

2. **큰 기능은 feature 브랜치 사용**
   - 새로운 페이지/API 추가
   - 여러 파일 수정이 필요한 작업
   - 며칠 이상 걸리는 작업

3. **매일 develop 동기화**
   ```bash
   git checkout develop
   git pull origin develop
   ```

4. **자주 커밋, 자주 푸시**
   - 작업 단위로 커밋
   - 하루 종료 전 반드시 푸시

### ❌ 피해야 할 것

1. main에 직접 커밋 금지
2. 오래된 브랜치 방치 금지 (1주일 이상)
3. 거대한 커밋 금지 (작게 쪼개기)

---

## 📝 커밋 메시지 규칙

### 형식
```
<타입>: <제목>

<본문> (선택)
```

### 타입
- `feat`: 새로운 기능
- `fix`: 버그 수정
- `docs`: 문서 수정
- `style`: 코드 포맷팅 (기능 변경 없음)
- `refactor`: 코드 리팩토링
- `test`: 테스트 코드
- `chore`: 빌드, 설정 파일 수정

### 예시
```bash
git commit -m "feat: 강사 등록 API 추가"
git commit -m "fix: 강사 삭제 시 외래키 오류 수정"
git commit -m "docs: API 문서 업데이트"
git commit -m "refactor: InstructorService 코드 정리"
```

---

## 🚀 실전 시나리오

### 시나리오 1: 프론트엔드 - 새 페이지 개발

```bash
# 1. 브랜치 생성
git checkout develop
git pull origin develop
git checkout -b feature/frontend-강사상세페이지

# 2. 작업
# ... 코딩 ...

# 3. 커밋
git add .
git commit -m "feat: 강사 상세 페이지 UI 구현"

# 4. 푸시
git push origin feature/frontend-강사상세페이지

# 5. PR 생성 & 병합
# GitHub에서 PR 생성 → 백엔드 개발자 확인 → 병합

# 6. 정리
git checkout develop
git pull origin develop
git branch -d feature/frontend-강사상세페이지
```

### 시나리오 2: 백엔드 - API 수정

```bash
# 1. 브랜치 생성
git checkout develop
git pull origin develop
git checkout -b feature/backend-강사API개선

# 2. 작업 & 커밋
git add .
git commit -m "feat: 강사 조회 API에 userId 필드 추가"

# 3. 푸시 & PR
git push origin feature/backend-강사API개선
# GitHub에서 PR 생성

# 4. 프론트엔드 개발자에게 알림
# "강사 API 수정했어요. develop에 병합했으니 확인해주세요!"
```

### 시나리오 3: 긴급 버그 수정

```bash
# 1. hotfix 브랜치 생성
git checkout main
git pull origin main
git checkout -b hotfix/로그인오류수정

# 2. 수정 & 커밋
git add .
git commit -m "fix: 로그인 시 토큰 만료 오류 수정"

# 3. main에 병합
git checkout main
git merge hotfix/로그인오류수정
git push origin main

# 4. develop에도 병합
git checkout develop
git merge hotfix/로그인오류수정
git push origin develop

# 5. 즉시 배포
cd backend/deploy
./deploy.cmd
```

---

## 🔧 Git 설정 팁

### 유용한 Git 명령어

```bash
# 현재 브랜치 확인
git branch

# 원격 브랜치 목록
git branch -r

# 브랜치 삭제
git branch -d feature/완료된기능

# 원격 브랜치 삭제
git push origin --delete feature/완료된기능

# 커밋 로그 예쁘게 보기
git log --oneline --graph --all

# 변경사항 임시 저장
git stash
git stash pop

# 마지막 커밋 메시지 수정
git commit --amend
```

### Git Alias 설정 (선택)

```bash
# ~/.gitconfig에 추가
[alias]
    co = checkout
    br = branch
    ci = commit
    st = status
    lg = log --oneline --graph --all
```

---

## 📊 브랜치 수명 주기

```
feature 브랜치: 1-7일
  ↓ (PR & 병합)
develop: 항상 유지
  ↓ (안정화 후 병합)
main: 항상 유지
  ↓ (배포)
운영 서버
```

---

## 🎯 핵심 원칙

1. **main은 항상 배포 가능한 상태**
2. **develop에서 개발, main에서 배포**
3. **큰 기능은 feature 브랜치, 작은 수정은 develop 직접**
4. **자주 커밋, 자주 푸시, 자주 동기화**
5. **커밋 메시지는 명확하게**
6. **PR로 코드 리뷰 (간단하게라도)**

---

## 📞 협업 커뮤니케이션

### 작업 시작 전
- "강사 관리 페이지 작업 시작합니다"
- "강사 API 수정 중입니다"

### 작업 완료 후
- "강사 목록 API 완료했습니다. develop에 병합했어요"
- "강사 상세 페이지 PR 올렸습니다. 확인 부탁드려요"

### 충돌 발생 시
- "develop 병합 시 충돌 났어요. 같이 봐주실 수 있나요?"

---

## 🔄 주간 루틴

### 매일
- 작업 시작 전: `git pull origin develop`
- 작업 종료 전: 커밋 & 푸시

### 매주 금요일
- develop → main 병합 검토
- 불필요한 브랜치 정리
- 다음 주 작업 계획

### 배포 전
- develop 테스트
- main 병합
- 태그 생성
- 배포
- 배포 확인

---

## 🆘 문제 해결

### Q: 충돌이 났어요!
```bash
# 1. 현재 작업 저장
git stash

# 2. 최신 코드 받기
git pull origin develop

# 3. 작업 복원
git stash pop

# 4. 충돌 해결 후 커밋
git add .
git commit -m "fix: 충돌 해결"
```

### Q: 잘못 커밋했어요!
```bash
# 마지막 커밋 취소 (변경사항 유지)
git reset --soft HEAD~1

# 마지막 커밋 완전 취소 (변경사항 삭제)
git reset --hard HEAD~1
```

### Q: 브랜치를 잘못 만들었어요!
```bash
# 브랜치 이름 변경
git branch -m 잘못된이름 올바른이름

# 원격에 반영
git push origin :잘못된이름 올바른이름
```

---

## 📚 참고 자료

- [Git 공식 문서](https://git-scm.com/doc)
- [GitHub Flow](https://guides.github.com/introduction/flow/)
- [Conventional Commits](https://www.conventionalcommits.org/)

---

**마지막 업데이트:** 2026-01-16
**작성자:** 날리자쿠 개발팀
