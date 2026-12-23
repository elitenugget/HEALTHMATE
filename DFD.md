# HEALTHMATE 데이터 흐름도 (DFD)

## 1. 문서 개요

이 문서는 React, Spring Boot, Oracle AI Database 26ai 및 별도 AI 에이전트 사이의 데이터 흐름을 정의한다.

- 데이터 저장소는 ERD에 확정된 15개 테이블만 사용한다.
- 프로세스 순서는 건강 목표 → 신체 측정 → 음식 → 식단 → 수분 섭취 → 레시피 → 운동 기록 → 운동 루틴 → 별도 회원 관리로 통일한다.
- 회원가입·로그인·로그아웃 및 접근 권한 제어는 필수지만, Spring Security 또는 일반 세션 기반 직접 구현 중 어떤 방식을 사용할지는 로그인 구현 단계에서 결정한다.
- 1~2단계에는 검증용 임시 `member_id`를 사용할 수 있고, 3단계 이후에는 서버 세션의 인증된 `member_id`를 사용한다.
- 일반 `Controller`는 동기식 요청, `ReactController`는 React의 비동기식 REST API 요청을 처리한다.
- `@Async`와 `@EnableAsync`는 사용하지 않으며 구체적인 비동기 처리 방식은 실제 구현 단계에서 결정한다.
- DB Cascade 없이 Service의 `@Transactional` 안에서 자식을 먼저 삭제하고 부모를 삭제한다.
- 1~3단계와 HEALTHMATE 통합 테스트가 끝난 뒤 별도 AI 에이전트를 개발하고 React에 연결한다.

## 2. DFD 표기

| 표기 | 의미 |
|---|---|
| `E` | 외부 엔티티: 사용자, 개발자, 별도 AI 에이전트 |
| `P` | 프로세스: 입력 검증, 처리, 조회 및 변경 기능 |
| `D` | 데이터 저장소: Oracle AI Database 26ai의 기존 테이블 |
| 화살표 | 요청, 응답, 저장·조회 및 연계 흐름 |

## 3. Level 0 Context Diagram

```mermaid
flowchart LR
    E1["E1 사용자"]
    E2["E2 개발자"]
    E3["E3 별도 AI 에이전트<br/>healthmate-agent<br/>Python-FastAPI + CSV + Ollama"]
    P0["P0 HEALTHMATE<br/>React + Spring Boot + Oracle AI Database 26ai"]

    E1 -->|"가입·로그인 / 세션 쿠키 / CRUD 요청"| P0
    P0 -->|"인증 결과 / 개인 기록 / 처리 결과"| E1
    E2 -->|"기본 음식·운동 기준 데이터"| P0
    P0 -->|"등록 결과"| E2
    P0 -->|"HEALTHMATE 완성 후 React AI 링크"| E3
    E1 -->|"별도 화면에서 질문"| E3
    E3 -->|"CSV 검색·Ollama 답변"| E1
```

- React는 Oracle DB에 직접 접근하지 않고 Spring Boot에 요청한다.
- 개발자는 기본 제공 `foods`와 `exercises` 데이터를 사전에 제공한다.
- AI 에이전트는 HEALTHMATE 완성 후 독립 프로젝트로 개발한다.
- AI 에이전트는 Spring Boot나 Oracle DB에 직접 접근하지 않는다.
- AI용 CSV는 HEALTHMATE의 신규 DB 저장소가 아니다.

## 4. Level 1 전체 DFD

```mermaid
flowchart TB
    E1["E1 사용자"]
    E2["E2 개발자"]
    E3["E3 별도 AI 에이전트"]
    UI["React UI"]
    C["Spring Boot 요청 계층<br/>Controller: 동기식<br/>ReactController: 비동기식 REST API"]
    S["공통 Service·Repository<br/>검증·소유권·트랜잭션"]

    P1["P1 건강 목표"]
    P2["P2 신체 측정"]
    P3["P3 음식"]
    P4["P4 식단"]
    P5["P5 수분 섭취"]
    P6["P6 레시피"]
    P7["P7 운동 기록"]
    P8["P8 운동 루틴"]
    P9["P9 별도 회원 관리"]

    D1[("D1 members")]
    D2[("D2 health_goals")]
    D3[("D3 body_measurements")]
    D4[("D4 foods")]
    D5[("D5 member_foods")]
    D6[("D6 meal_diaries")]
    D7[("D7 meal_diary_foods")]
    D8[("D8 recipes")]
    D9[("D9 recipe_ingredients")]
    D10[("D10 exercises")]
    D11[("D11 exercise_diaries")]
    D12[("D12 exercise_set_records")]
    D13[("D13 exercise_routines")]
    D14[("D14 exercise_routine_items")]
    D15[("D15 water_intakes")]

    E1 -->|"화면 입력·CRUD 요청"| UI
    UI -->|"동기식 또는 REST 요청 + 세션 쿠키"| C
    C --> S
    S --> P1
    S --> P2
    S --> P3
    S --> P4
    S --> P5
    S --> P6
    S --> P7
    S --> P8
    S --> P9
    C -->|"처리 결과"| UI
    UI -->|"목록·상세·상태"| E1

    E2 -->|"기본 음식"| P3
    E2 -->|"기본 운동"| P7
    UI -->|"AI URL 열기"| E3
    E3 -->|"별도 답변"| E1

    P1 -->|"회원 확인"| D1
    P1 <-->|"목표 CRUD"| D2
    P2 -->|"회원 확인"| D1
    P2 <-->|"측정 CRUD"| D3
    P3 -->|"작성 회원 확인"| D1
    P3 <-->|"음식 CRUD"| D4
    P3 <-->|"즐겨찾기·별칭·기본량"| D5
    P4 -->|"회원 확인"| D1
    P4 -->|"음식 기준값"| D4
    P4 <-->|"식사 묶음"| D6
    P4 <-->|"영양 스냅샷"| D7
    P5 -->|"회원 확인"| D1
    P5 <-->|"수분 CRUD"| D15
    P6 -->|"회원 확인"| D1
    P6 -->|"재료 음식"| D4
    P6 <-->|"레시피"| D8
    P6 <-->|"재료"| D9
    P7 -->|"회원 확인"| D1
    P7 <-->|"운동 기준정보"| D10
    P7 <-->|"개인 운동 기록"| D11
    P7 <-->|"세트 기록"| D12
    P8 -->|"회원 확인"| D1
    P8 -->|"운동 종류"| D10
    P8 <-->|"루틴"| D13
    P8 <-->|"루틴 항목"| D14
    P9 <-->|"계정·프로필·로그인 정보"| D1
```

## 5. Controller·Service·Repository 흐름

```mermaid
flowchart LR
    U["사용자"]
    R["React"]
    C1["XxxController<br/>동기식 요청"]
    C2["XxxReactController<br/>비동기식 REST API 요청"]
    S["동일한 XxxService<br/>검증·소유권·@Transactional"]
    RP["동일한 XxxRepository"]
    DB[("Oracle AI Database 26ai<br/>15개 테이블")]

    U --> R
    R --> C1
    R --> C2
    C1 --> S
    C2 --> S
    S --> RP
    RP --> DB
    DB --> RP
    RP --> S
    S --> C1
    S --> C2
    C1 --> R
    C2 --> R
```

- 두 Controller는 동일한 Service와 Repository 흐름을 사용한다.
- ReactController의 “비동기식”은 브라우저가 REST API를 호출하고 응답 후 화면을 갱신하는 요청 방식이다.
- 백엔드 메서드에 `@Async`를 붙이거나 `@EnableAsync`로 실행기를 활성화하지 않는다.
- Promise, 로딩 상태, 요청 병렬화 등은 실제 구현 단계에서 결정한다.

## 6. 주요 테마 및 별도 회원 관리 개별 흐름

### 6.1 건강 목표

```mermaid
flowchart LR
    U["사용자"] -->|"목표 유형·값·단위·기간·상태"| P["P1 건강 목표"]
    P -->|"회원·소유권 확인"| M[("members")]
    P <-->|"CRUD"| G[("health_goals")]
    P -->|"목록·상세·결과"| U
```

- 입력: `goal_type`, `target_value`, `target_unit`, `start_value`, `start_date`, `end_date`, `goal_status`
- 출력: 회원별 목표 목록·상세와 CRUD 결과
- 연계: 1~2단계 임시 ID, 3단계 이후 세션 `member_id`
- 삭제: 소유권 확인 후 대상 목표만 삭제한다.

### 6.2 신체 측정

```mermaid
flowchart LR
    U["사용자"] -->|"측정일·체중·체지방률·근육량·메모"| P["P2 신체 측정"]
    P -->|"회원 확인"| M[("members")]
    P <-->|"측정 이력 CRUD"| B[("body_measurements")]
    P -->|"날짜별 목록·상세"| U
```

- 입력: `measured_date`, `weight_kg`, `body_fat_percent`, `muscle_mass_kg`, `memo`
- 출력: 날짜순 측정 이력
- 연계: `members.current_weight_kg`는 현재값, `body_measurements`는 이력이다.
- 삭제: 회원 소유권 확인 후 대상 행만 삭제한다.

### 6.3 음식

```mermaid
flowchart LR
    DEV["개발자"] -->|"기본 음식"| P["P3 음식"]
    U["사용자"] -->|"음식·즐겨찾기·별칭·기본량"| P
    P -->|"작성 회원 확인"| M[("members")]
    P <-->|"공용·개인 음식"| F[("foods")]
    P <-->|"회원별 음식 설정"| MF[("member_foods")]
    P -->|"검색·선택 목록·결과"| U
```

- 입력: 음식 기준 영양정보·공개 여부, `food_id`, 별칭·기본 섭취량·즐겨찾기
- 출력: 기본 음식, 회원 등록 음식, 회원별 저장 음식
- 연계: `member_foods`가 `members`와 `foods`를 연결한다.
- 삭제:
  - `foods`가 `member_foods`, `meal_diary_foods`, `recipe_ingredients`에서 참조 중이면 물리 삭제를 제한한다.
  - 다른 회원이 사용 중인 공용 음식은 임의로 삭제하지 않는다.

### 6.4 식단

```mermaid
flowchart LR
    U["사용자"] -->|"날짜·유형·시각·음식·섭취량"| P["P4 식단"]
    P -->|"회원 확인"| M[("members")]
    P -->|"음식·영양 기준값"| F[("foods")]
    P <-->|"부모 식사"| MD[("meal_diaries")]
    P <-->|"자식 음식·영양 스냅샷"| MDF[("meal_diary_foods")]
    P -->|"식단·영양 결과"| U
    MDF -. "삭제 먼저" .-> MD
```

- 입력: `meal_date`, `meal_type`, `meal_time`, `memo`, `food_id`, `serving_g`
- 연계: 목록에 없는 음식은 `foods`에 등록한 후 선택할 수 있다.
- 보존: 계산한 칼로리·탄수화물·단백질·지방을 `meal_diary_foods`에 저장한다.
- 삭제: 트랜잭션 안에서 `meal_diary_foods` 후 `meal_diaries` 순으로 삭제한다.

### 6.5 수분 섭취

```mermaid
flowchart LR
    U["사용자"] -->|"섭취 시각·용량·메모"| P["P5 수분 섭취"]
    P -->|"회원 확인"| M[("members")]
    P <-->|"CRUD"| W[("water_intakes")]
    P -->|"목록·상세·합계"| U
```

- 입력: `intake_at`, `intake_ml`, `memo`
- 출력: 회원별 수분 기록과 이후 단계의 일일 합계
- 연계·삭제: 인증 회원의 기록만 조회·변경하고 대상 행만 삭제한다.

### 6.6 레시피

```mermaid
flowchart LR
    U["사용자"] -->|"레시피·재료·사용량·순서"| P["P6 레시피"]
    P -->|"회원 확인"| M[("members")]
    P -->|"재료 음식·영양값"| F[("foods")]
    P <-->|"부모 레시피"| R[("recipes")]
    P <-->|"자식 재료"| RI[("recipe_ingredients")]
    P -->|"상세·1인분 영양값"| U
    RI -. "삭제 먼저" .-> R
```

- 입력: 레시피명·설명·인분 수·공개 여부, `food_id`·재료 사용량·순서
- 연계: `foods`의 기준 제공량과 영양값을 참조한다.
- 삭제: 트랜잭션 안에서 `recipe_ingredients` 후 `recipes` 순으로 삭제한다.

### 6.7 운동 기록

```mermaid
flowchart LR
    DEV["개발자"] -->|"기본 운동"| P["P7 운동 기록"]
    U["사용자"] -->|"운동 선택·수행 기록·세트"| P
    P -->|"회원 확인"| M[("members")]
    P <-->|"운동 기준정보"| E[("exercises")]
    P <-->|"부모 운동 기록"| ED[("exercise_diaries")]
    P <-->|"자식 세트"| ES[("exercise_set_records")]
    P -->|"개인 운동 기록·결과"| U
    ES -. "삭제 먼저" .-> ED
```

- 기본 화면은 `exercises`가 아니라 개인 `exercise_diaries` 목록이다.
- 입력: 운동 종류, 수행일·시각·시간·강도·칼로리·메모, 세트·반복·중량·휴식
- 삭제:
  - `exercise_set_records` 후 `exercise_diaries` 순으로 삭제한다.
  - `exercises`가 `exercise_diaries`나 `exercise_routine_items`에서 참조 중이면 삭제를 제한한다.
  - 다른 회원이 사용 중인 공용 운동은 임의로 삭제하지 않는다.

### 6.8 운동 루틴

```mermaid
flowchart LR
    U["사용자"] -->|"루틴·운동 순서·목표값"| P["P8 운동 루틴"]
    P -->|"회원 확인"| M[("members")]
    P -->|"운동 종류"| E[("exercises")]
    P <-->|"부모 루틴"| R[("exercise_routines")]
    P <-->|"자식 항목"| RI[("exercise_routine_items")]
    P -->|"루틴 상세·순서·목표"| U
    RI -. "삭제 먼저" .-> R
```

- 입력: 루틴명·설명·공개 여부, 운동 ID·순서·목표 세트·반복·시간·중량
- 연계: 루틴 항목은 `exercises`를 참조한다.
- 삭제: `exercise_routine_items` 후 `exercise_routines` 순으로 삭제한다.

### 6.9 별도 회원 관리

```mermaid
flowchart LR
    U["사용자"] -->|"가입·로그인·로그아웃·프로필·단위"| P["P9 별도 회원 관리"]
    P <-->|"계정·password_hash·프로필·상태"| M[("members")]
    P -->|"세션 생성·확인·종료"| U
    P -->|"인증 member_id"| O["주요 테마 소유권 검사"]
```

- 인증 방식은 Spring Security 또는 일반 세션 기반 직접 구현 중 추후 결정한다.
- 비밀번호 원문은 저장하지 않고 `password_hash`만 저장하며 응답에 노출하지 않는다.
- 회원 탈퇴 시 연관 데이터의 보존·익명화·삭제 방식은 추후 결정한다.
- 회원 물리 삭제 또는 `member_status` 변경 여부도 추후 결정한다.
- 정책 확정 전에는 회원과 연관 기록을 임의로 물리 삭제하지 않는다.
- 다른 회원이 사용 중인 해당 회원 작성 공용 음식·운동도 임의로 삭제하지 않는다.

## 7. 프로세스별 입출력 및 연관 테이블

| 순서 | 프로세스 | 핵심 입력 | 주요 출력·처리 | 읽기 | 쓰기 |
|---:|---|---|---|---|---|
| 1 | 건강 목표 | 목표 유형·값·단위·기간·상태 | 목표 CRUD | `members`, `health_goals` | `health_goals` |
| 2 | 신체 측정 | 측정일·신체값·메모 | 측정 이력 CRUD | `members`, `body_measurements` | `body_measurements` |
| 3 | 음식 | 영양정보·공개 여부·즐겨찾기·별칭 | 음식·회원별 설정 | `members`, `foods`, `member_foods` | `foods`, `member_foods` |
| 4 | 식단 | 식사·음식·섭취량 | 식사와 영양 스냅샷 | `members`, `foods`, `meal_diaries`, `meal_diary_foods` | `foods`(신규 시), `meal_diaries`, `meal_diary_foods` |
| 5 | 수분 섭취 | 시각·용량·메모 | 수분 CRUD·합계 | `members`, `water_intakes` | `water_intakes` |
| 6 | 레시피 | 레시피·재료·사용량·순서 | 레시피 CRUD·영양 계산 | `members`, `foods`, `recipes`, `recipe_ingredients` | `recipes`, `recipe_ingredients` |
| 7 | 운동 기록 | 운동 기준정보·수행·세트 | 실제 운동·세트 CRUD | `members`, `exercises`, `exercise_diaries`, `exercise_set_records` | `exercises`(신규 시), `exercise_diaries`, `exercise_set_records` |
| 8 | 운동 루틴 | 루틴·운동 순서·목표 | 루틴·항목 CRUD | `members`, `exercises`, `exercise_routines`, `exercise_routine_items` | `exercise_routines`, `exercise_routine_items` |
| 9 | 별도 회원 관리 | 로그인·프로필·설정 | 가입·인증·소유권 기준 | `members` | `members` |

## 8. 데이터 저장소

| 번호 | 저장소 | 핵심 데이터 |
|---:|---|---|
| D1 | `members` | 계정·해시·프로필·설정 |
| D2 | `health_goals` | 건강 목표 |
| D3 | `body_measurements` | 신체 측정 이력 |
| D4 | `foods` | 음식 기준정보 |
| D5 | `member_foods` | 즐겨찾기·별칭·기본량 |
| D6 | `meal_diaries` | 식사 묶음 |
| D7 | `meal_diary_foods` | 섭취 음식·영양 스냅샷 |
| D8 | `recipes` | 레시피 |
| D9 | `recipe_ingredients` | 레시피 재료 |
| D10 | `exercises` | 운동 기준정보 |
| D11 | `exercise_diaries` | 개인 운동 기록 |
| D12 | `exercise_set_records` | 운동 세트 |
| D13 | `exercise_routines` | 운동 루틴 |
| D14 | `exercise_routine_items` | 루틴 항목 |
| D15 | `water_intakes` | 수분 기록 |

## 9. 공통 인증·소유권 원칙

### 9.1 1~2단계

- 테스트용 임시 `member_id`로 CRUD와 Repository 기능을 검증할 수 있다.
- Service에서 회원 존재와 FK 관계를 확인한다.
- 임시 ID는 최종 인증 방식이 아니며 프로필 선택·전환 UI를 남기지 않는다.

### 9.2 3단계

- 가입·로그인·로그아웃 및 접근 권한 제어를 구현한다.
- Spring Security 또는 일반 세션 직접 구현 중 하나를 확정한다.
- 어느 방식을 선택해도 서버 세션의 `member_id`를 사용한다.
- React가 전달한 임의 `member_id`를 소유권 근거로 신뢰하지 않는다.
- 개인 기록의 조회·수정·삭제 전에 세션 회원과 대상 소유자를 비교한다.

## 10. 공통 삭제 정책

```mermaid
flowchart LR
    A["삭제 요청"] --> B["세션 회원·소유권·참조 확인"]
    B --> C["Service @Transactional"]
    C --> D["자식 Repository 삭제"]
    D --> E["부모 Repository 삭제"]
    E --> F["커밋"]
    D -. 실패 .-> G["전체 롤백"]
    E -. 실패 .-> G
```

| 기능 | 먼저 삭제 | 나중에 삭제 |
|---|---|---|
| 식단 | `meal_diary_foods` | `meal_diaries` |
| 레시피 | `recipe_ingredients` | `recipes` |
| 운동 기록 | `exercise_set_records` | `exercise_diaries` |
| 운동 루틴 | `exercise_routine_items` | `exercise_routines` |

- `ON DELETE CASCADE`와 `ON DELETE SET NULL`을 사용하지 않는다.
- `CascadeType.REMOVE`와 `orphanRemoval = true`도 사용하지 않는다.
- `foods`가 `member_foods`, `meal_diary_foods`, `recipe_ingredients`에서 참조 중이면 삭제를 제한한다.
- `exercises`가 `exercise_diaries`, `exercise_routine_items`에서 참조 중이면 삭제를 제한한다.
- 다른 회원이 사용하는 공용 음식과 운동은 임의로 삭제하지 않는다.
- 회원 탈퇴 데이터 처리와 회원 물리 삭제 또는 상태 변경 여부는 추후 결정한다.
- 기본키는 갱신하지 않는다.

## 11. 식단 영양값 보존

```mermaid
flowchart LR
    F["foods 기준 영양값"] --> S["실제 serving_g"]
    S --> C["섭취량 비율 계산"]
    C --> M[("meal_diary_foods 스냅샷")]
    U["foods 변경"] --> H["과거 식단은 스냅샷 사용"]
    M --> H
```

- 계산된 칼로리·탄수화물·단백질·지방을 `meal_diary_foods`에 저장한다.
- 이후 `foods`가 변경되어도 과거 식단 결과는 바뀌지 않는다.

## 12. 독립 AI 에이전트

```mermaid
flowchart LR
    R["완성된 HEALTHMATE React"] --> L["AI 링크"]
    L --> A["별도 healthmate-agent"]
    A --> C[("별도 CSV")]
    A --> O["Ollama"]
    A -. "직접 접근 금지" .-> S["HEALTHMATE Spring Boot"]
    A -. "직접 접근 금지" .-> D[("HEALTHMATE Oracle DB")]
```

- AI 에이전트는 HEALTHMATE 통합 테스트와 완성 이후 개발한다.
- Spring Boot는 AI 요청을 중계하지 않고 AI는 Oracle DB에 직접 접근하지 않는다.
- AI 장애가 발생해도 HEALTHMATE CRUD는 독립적으로 동작한다.

## 13. 개발 단계

```mermaid
flowchart LR
    S1["① 기본 CRUD"]
    S2["② Query Method 부가 기능"]
    S3["③ 로그인·접근 권한"]
    T["HEALTHMATE 통합 테스트"]
    H["HEALTHMATE 완성"]
    S4["④ 독립 AI 에이전트<br/>React 연결"]
    S1 --> S2 --> S3 --> T --> H --> S4
```

1. 15개 테이블의 Entity, DTO, Repository, Service, 동기식 Controller와 ReactController로 기본 CRUD를 구현한다.
2. Repository Query Method로 검색·조건 조회·집계를 구현한다.
3. 로그인·로그아웃과 접근 권한을 구현하고 인증 방식을 확정한다.
4. HEALTHMATE 통합 테스트에서 CRUD·조회·인증·소유권·부모-자식 트랜잭션을 함께 검증한다.
5. HEALTHMATE 완성 후 독립 AI 에이전트를 개발하고 React 링크로 연결한다.

## 14. 범위 밖 항목

- 15개 테이블 이외의 신규 저장소
- DB Cascade 삭제와 기본키 갱신
- `@Async` 또는 `@EnableAsync`
- 인증 방식을 문서 단계에서 Spring Security로 확정하는 것
- 회원 탈퇴 데이터를 미확정 정책으로 일괄 삭제하는 것
- AI의 HEALTHMATE DB 직접 접근 또는 Spring Boot 중계

