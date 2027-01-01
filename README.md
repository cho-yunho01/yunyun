# Plani

**할 일 관리와 습관 형성을 위한 개인 생산성 서비스**

## 1. 프로젝트 소개

Plani는 날짜별 할 일과 개인 습관을 관리할 수 있는 웹 기반 서비스입니다.

사용자는 캘린더를 통해 날짜별 할 일을 등록하고 관리할 수 있으며, 습관별 실천 여부를 기록하여 꾸준한 생활 습관을 형성할 수 있습니다.

## 2. 프로젝트 목적

- 개인 프로젝트를 통한 기획부터 배포까지의 전체 개발 과정 경험
- 프론트엔드와 백엔드 간 REST API 통신 구현
- Spring Security와 JWT를 활용한 사용자 인증 구현
- Docker를 활용한 애플리케이션 배포 경험
- PostgreSQL을 활용한 데이터베이스 설계 및 관리

## 3. 주요 기능

### 3.1 회원 관리
- 회원가입
- 로그인 및 로그아웃
- 사용자별 데이터 관리

### 3.2 할 일 관리 (Todo)
- 캘린더 기반 날짜 선택
- 날짜별 할 일 등록
- 할 일 수정 및 삭제
- 할 일 완료 및 미완료 상태 변경

### 3.3 습관 관리 (Habit)
- 습관 등록 및 삭제
- 습관별 설명 작성
- 습관별 실천 여부 기록
- 습관별 캘린더를 통한 날짜별 실천 현황 확인

## 4. 기술 스택

### Frontend
- Vue 3
- Vercel

### Backend
- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT
- Docker
- Render

### Database
- PostgreSQL
- Neon

## 5. 시스템 아키텍처

추후 배포 구성 및 시스템 아키텍처 작성 예정

## 6. 개발 진행 상황

- [x] 프로젝트 기획
- [x] 요구사항 명세서 작성
- [x] API 명세서 작성
- [ ] 프론트엔드 개발
- [ ] 백엔드 개발
- [ ] Docker 기반 배포
- [ ] 서비스 운영 및 개선

## 7. Git Commit Convention

커밋 메시지는 작업 유형을 구분할 수 있도록 다음 규칙을 사용합니다.

### Commit Type

| Type | Description |
|---|---|
| `feat` | 새로운 기능 추가 |
| `fix` | 버그 및 오류 수정 |
| `docs` | 문서 수정 (README 등) |
| `style` | 코드 포맷팅 및 스타일 수정 |
| `refactor` | 기능 변경 없는 코드 구조 개선 |
| `test` | 테스트 코드 작성 및 수정 |
| `chore` | 설정 파일 및 기타 작업 |
| `build` | 빌드 관련 설정 및 작업 |
| `deploy` | 배포 관련 작업 |

### Commit Message Format

```text
type: 작업 내용
```

### Commit Message Examples

```text
feat: 회원가입 기능 구현
feat: 날짜별 할 일 등록 기능 추가
fix: JWT 인증 오류 수정
docs: README 프로젝트 소개 수정
refactor: 회원 서비스 코드 구조 개선
test: 할 일 서비스 테스트 코드 작성
chore: 프로젝트 의존성 추가
build: Dockerfile 작성
deploy: Render 배포 설정
```

### Commit Rules

- 커밋 메시지는 작업 내용을 간결하게 작성합니다.
- 하나의 커밋에는 가급적 하나의 작업 단위를 포함합니다.
- 작업 유형에 맞는 Commit Type을 사용합니다.
- 의미 없는 메시지(`수정`, `테스트`, `작업 완료` 등)는 지양합니다.
