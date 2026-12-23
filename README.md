# HEALTHMATE

개인의 식단, 운동, 수분 섭취, 신체 측정 및 건강 목표를 기록하고 관리하는 웹 서비스입니다. 회원별 데이터를 관리하며, 별도로 개발한 AI 에이전트를 연동하여 건강 정보와 개인 건강 기록에 관한 질문에 답변할 수 있습니다.

## 1. 주요 기능

| 메뉴 | 기능 |
| --- | --- |
| 대시보드 | 오늘의 건강 기록 및 최근 신체 측정 정보 조회 |
| 건강 목표 | 목표 등록·수정·삭제, 상태별 조회 |
| 신체 측정 | 체중·체지방률·골격근량 기록, 기간별·최근 기록 조회 |
| 음식 | 음식 검색·정렬·페이징, 내 음식 관리 및 즐겨찾기 |
| 식단 기록 | 날짜별 식단 조회, 섭취 음식 등록 및 관리 |
| 수분 섭취 | 날짜별 수분 기록 조회, 빠른 등록 |
| 레시피 | 레시피 검색·정렬·페이징, 재료 관리 |
| 운동 기록 | 날짜별 운동 기록 조회, 운동 검색 및 세트 관리 |
| 운동 루틴 | 루틴 검색·정렬·페이징, 구성 운동 관리 |
| 회원 관리 | 회원가입, 로그인, 로그아웃, 프로필 관리 및 회원 탈퇴 |
| AI 건강 상담 | 건강 지식 검색, 로그인 회원의 건강 기록 조회 및 실시간 답변 |

## 2. 사용 기술

| 구분 | 기술 |
| --- | --- |
| Java | Java 21, Spring Boot 4.1.1, Spring MVC, Spring Data JPA, Lombok |
| 인증 및 인가 | Spring Security, HTTP 세션, CSRF 보호, DelegatingPasswordEncoder |
| 데이터베이스 | Oracle Database 26ai Free, H2(개발·테스트용) |
| React | React 19, Vite, Axios, Bootstrap, React-Bootstrap |
| AI | Python, FastAPI, Uvicorn, Ollama, Gemma 3 4B |
| 빌드 및 검사 | Gradle, JUnit, npm, Oxlint |

## 3. 프로젝트 구조

```text
HEALTHMATE/
├── src/
│   ├── main/
│   │   ├── java/min/boot/healthmate/
│   │   │   ├── members/
│   │   │   ├── health_goals/
│   │   │   ├── body_measurements/
│   │   │   ├── foods/
│   │   │   ├── member_foods/
│   │   │   ├── meal_diaries/
│   │   │   ├── meal_diary_foods/
│   │   │   ├── water_intakes/
│   │   │   ├── recipes/
│   │   │   ├── recipe_ingredients/
│   │   │   ├── exercises/
│   │   │   ├── exercise_diaries/
│   │   │   ├── exercise_set_records/
│   │   │   ├── exercise_routines/
│   │   │   ├── exercise_routine_items/
│   │   │   └── security/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── schema.sql
│   └── test/
├── react/
│   └── src/
│       ├── api/
│       ├── components/
│       ├── layout/
│       └── pages/
├── build.gradle
├── ERD.md
├── DFD.md
└── AGENTS.md
```

### 데이터 흐름

```text
React → Axios → Controller → Service → Repository → Oracle
                  ↑             ↓
                  └── DTO ←── Entity
```

- DTO와 Entity는 각각 요청·응답 데이터와 DB 영속 데이터를 담당합니다. `getter`와 `setter`를 이용해 직접 변환합니다.
- 전체조회, 상세조회, 등록, 수정, 삭제는 Spring Data JPA 기본 메서드를 활용합니다.
- 조건 조회와 검색은 Repository의 Query Method를 활용합니다.
- Java는 `camelCase`, DB 및 JSON은 `snake_case` 명명 규칙을 사용합니다.
- 연관 데이터 삭제는 Service의 트랜잭션에서 자식 데이터를 먼저 삭제한 뒤 부모 데이터를 삭제합니다.

## 4. 데이터베이스 설계

총 15개 테이블로 구성됩니다.

| 영역 | 테이블 |
| --- | --- |
| 회원 | `members` |
| 건강 목표 | `health_goals` |
| 신체 측정 | `body_measurements` |
| 음식 | `foods`, `member_foods` |
| 식단 | `meal_diaries`, `meal_diary_foods` |
| 수분 | `water_intakes` |
| 레시피 | `recipes`, `recipe_ingredients` |
| 운동 | `exercises`, `exercise_diaries`, `exercise_set_records` |
| 운동 루틴 | `exercise_routines`, `exercise_routine_items` |

상세 설계는 [ERD.md](ERD.md), 데이터 흐름은 [DFD.md](DFD.md)를 참고합니다.

## 5. 실행 방법

### 사전 준비

- JDK 21, Node.js 및 npm, Oracle Database를 준비합니다.
- Oracle에 프로젝트용 스키마를 준비하고 `src/main/resources/schema.sql`을 참고하여 테이블을 생성합니다.
- `src/main/resources/application-oracle.yml`의 데이터베이스 연결 정보를 자신의 실행 환경에 맞게 설정합니다. 연결 주소, 계정명 및 비밀번호는 개인 환경에서 관리합니다.
- `application.properties`에서 활성 프로파일이 `oracle`인지 확인합니다. Oracle 프로파일에서는 SQL 자동 초기화가 꺼져 있으므로 스키마 준비가 먼저 필요합니다.

### Spring Boot 실행

프로젝트 루트에서 PowerShell을 실행합니다.

```powershell
.\gradlew.bat bootRun
```

기본 서버 주소는 `http://localhost:8088`입니다.

### React 개발 모드 실행

별도 PowerShell에서 프로젝트 루트를 기준으로 실행합니다.

```powershell
cd react
npm.cmd install
npm.cmd run dev
```

개발 화면은 `http://localhost:5173`에서 접속합니다. Vite의 `/api` 프록시를 통해 Spring Boot 서버와 통신합니다.

### React 빌드 및 Spring Boot 통합 실행

프로젝트 루트를 기준으로 React 빌드 결과를 Spring Boot 정적 리소스에 반영합니다.

```powershell
cd react
npm.cmd run build
cd ..
Copy-Item -Path .\react\dist\* -Destination .\src\main\resources\static -Recurse -Force
.\gradlew.bat clean build
.\gradlew.bat bootRun
```

빌드된 화면은 `http://localhost:8088`에서 이용할 수 있습니다.

## 6. AI 에이전트 연동

AI 에이전트는 별도 `HEALTHMATE_AI_AGENT` 프로젝트에서 실행됩니다.

```text
HEALTHMATE_AI_AGENT/
├── app/
│   ├── main.py             # FastAPI 요청 및 응답 처리
│   ├── agent.py            # 질문 분류 및 조회 도구 선택
│   ├── healthmate_api.py   # 인증된 건강 기록 API 호출
│   ├── knowledge.py        # CSV 건강 지식 검색
│   └── ollama_client.py    # Ollama 모델 답변 생성
├── data/                  # 건강 지식 CSV
└── static/                # 상담 화면 HTML, CSS, JavaScript
```

### 실행 순서

1. Ollama를 설치하고 `gemma3:4b` 모델을 준비합니다.
2. Ollama 서비스가 실행 중인지 확인합니다.
3. AI 에이전트 프로젝트 디렉터리에서 필요한 Python 패키지를 준비한 후 FastAPI를 실행합니다.

```powershell
ollama pull gemma3:4b
python -m pip install fastapi uvicorn httpx ollama anyio
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
```

4. HEALTHMATE에 로그인하고 AI 건강 상담 위젯을 엽니다. 상담 화면 주소는 `http://localhost:8000/chat-ui`입니다.

```text
HEALTHMATE React 화면
        ↓
FastAPI AI 에이전트
        ├── HEALTHMATE 조회 API
        ├── 건강 지식 CSV
        └── Ollama → Gemma 3 4B
```

AI는 인증된 세션을 이용하여 허용된 조회 API로 개인 건강 기록을 가져옵니다. Oracle DB에 직접 접속하지 않습니다. 일반 건강 지식은 CSV 검색 결과를 활용하며, 스트리밍 응답을 통해 답변을 표시합니다.

## 7. 인증 및 보안

- 회원가입 시 비밀번호는 해시로 저장됩니다.
- 로그인 후 HTTP 세션으로 인증 상태를 유지하며 로그아웃 시 세션을 종료합니다.
- Spring Security의 CSRF 보호 및 서버 측 소유권 검증을 적용합니다.
- 개인 데이터는 소유 회원 기준으로 관리하며, 공용 데이터는 공개 여부에 따라 접근 범위를 구분합니다.
- DB 계정, 비밀번호, 실제 회원 인증정보, 세션 쿠키 등은 공개 문서와 공유용 저장소에 포함하지 않도록 관리합니다.

## 8. 검사 방법

```powershell
# Java 테스트 (프로젝트 루트)
.\gradlew.bat test

# React 정적 검사 및 빌드
cd react
npm.cmd run lint
npm.cmd run build
```

주요 기능 검사에는 15개 테이블 CRUD, 조회 부가기능, 회원가입·로그인·로그아웃, 회원별 소유권, CSRF 보호 및 AI 상담 연동이 포함됩니다.

## 9. 관련 문서

- [ERD.md](ERD.md) — 데이터베이스 설계
- [DFD.md](DFD.md) — 데이터 흐름 설계
- [AGENTS.md](AGENTS.md) — 프로젝트 개발 지침
