# HEALTHMATE 개발 에이전트 지침

## 1. 기본 작업 원칙

- 사용자가 요청한 범위만 작업한다. 요청하지 않은 기능, 파일, 패키지, 테이블을 임의로 추가하거나 변경하지 않는다.
- 기존에 정상적으로 구현된 코드는 요청 없이 리팩터링하거나 변경하지 않는다.
- 오류가 발생하면 원인을 먼저 확인하고 해당 오류와 관련된 부분만 수정한다.
- 사용하지 않는 것으로 판단되는 파일이나 코드도 사용자 확인 없이 삭제하지 않는다.
- 기존 개발계획서, ERD.md, DFD.md 및 확정된 디렉터리 구조를 기준으로 작업한다. 문서 간 불일치가 있으면 임의로 결정하지 않고 사용자에게 확인한다.
- 초보 개발자가 이해할 수 있는 기본 문법과 명확한 코드로 작성한다. 불필요한 추상화와 복잡한 문법을 지양한다.
- 코드 작성 전 작업 대상과 변경 내용을 안내하고, 완료 후 변경 사항과 미확인 사항을 보고한다.

## 2. 라이브러리 및 설정 파일 관리

라이브러리 설치와 설정 파일 수정은 개발자가 직접 진행한다. 에이전트는 임의로 설치하거나 수정하지 않는다.

설치 또는 설정 변경이 필요하면 다음 내용을 먼저 안내하고 개발자의 작업 완료를 기다린다.

1. 필요한 라이브러리명과 사용 목적
2. 기존 개발환경과의 호환성 및 필요한 버전
3. 설치 명령어 또는 추가할 의존성 코드
4. 수정 대상 파일과 정확한 수정 위치
5. 변경 전후 설정 내용 및 확인 방법

직접 관리 대상:

- `build.gradle`, `settings.gradle`, Gradle Wrapper 설정
- `ServletInitializer.java` (임의 수정 금지)
- `application.properties` 및 기타 애플리케이션 설정 파일
- `package.json`, `package-lock.json`, `vite.config.js`
- `.gitignore`, 환경변수 및 SQL 파일

- 기존 설정 파일은 확인 및 분석할 수 있지만 직접 수정하지 않는다.
- 설정 파일을 직접 수정할 수 없다는 이유로 Java, JavaScript 코드에 설정값을 하드코딩하거나 별도의 설정 파일을 생성하지 않는다.
- `package-lock.json`은 개발자가 npm 명령을 실행하여 자동으로 갱신한다. 기존 의존성을 먼저 확인하고 중복 설치를 요청하지 않는다.
- 비밀번호와 인증정보를 코드에 하드코딩하지 않는다.
- 서버 실행, 빌드, 테스트 실행, 패키지 설치, DB 명령 실행 및 Git 작업은 사용자의 명시적인 허가 없이 수행하지 않는다.

## 3. 개발환경 및 기술 구성

- 백엔드: Java 21, Spring Boot MVC, Spring Data JPA, Gradle, Tomcat
- 내장 Tomcat 및 외부 Tomcat 사용 여부는 실행 및 배포 단계에 따라 결정한다.
- 기존 `ServletInitializer.java`는 임의로 수정하지 않는다.
- 데이터베이스: Oracle Database 26ai Free (15개 테이블)
- 프론트엔드: React, Vite, Axios, Bootstrap, React-Bootstrap
- 개발환경: Windows, IntelliJ IDEA
- 실제 라이브러리 버전 및 서버 설정은 기존 프로젝트 설정을 확인한다. 임의로 버전을 변경하지 않는다.

## 4. 백엔드 구현 원칙

- 확정된 15개 테이블별 DTO, Entity, Repository, Service, Controller, ReactController 구조를 유지한다.
- 한 테이블의 전체조회부터 삭제까지 완료한 후 다음 테이블로 넘어간다.
- 각 기능의 CRUD 구현 순서는 무조건 **전체조회 → 상세조회 → 등록 → 수정 → 삭제** 순서로 진행한다.
- 각 단계별 파일·클래스 구현 순서는 **DTO → 엔티티(Entity) → 리포지토리(Repository) → 서비스(Service) → 컨트롤러(Controller) → 리액트 컨트롤러(ReactController) → JSX** 순서로 진행한다.
- 데이터 접근은 Spring Data JPA를 사용하며, 기본 CRUD는 `JpaRepository`에서 제공하는 기본 메서드를 우선 사용한다.
- 기본 CRUD 구현 완료 후 검색, 조건 조회 등의 부가 기능은 Query Method를 사용한다.
- JPQL, Native Query, 직접 작성한 SQL은 사용자와 협의 없이 사용하지 않는다.
- Controller는 동기식 요청을, ReactController는 비동기식 REST API 요청을 처리한다. 동일한 Service와 Repository를 사용하며 요청 매핑이 충돌하지 않도록 한다.
- `@Async`, `@EnableAsync`는 사용하지 않는다. 구체적인 서버 측 비동기 처리 방식은 사용자와 협의 후 결정한다. React의 비동기 HTTP 요청과 서버 측 비동기 처리를 구분한다.
- DTO에 `@Component`를 사용하지 않고, Lombok의 `@Data` 및 `@AllArgsConstructor`는 사용하지 않는다.
- 단일 생성자에는 불필요한 `@Autowired`를 붙이지 않으며, 생성자는 필요한 형태로만 간결하게 작성한다.
- DB 컬럼명, 폼 입력 이름 및 JSON 키는 동일한 `snake_case` 명명 규칙을 유지한다.
- Java 필드의 명명 규칙은 Query Method 사용을 고려하여 결정하며, 필요한 경우 `@Column`, `@JsonProperty`를 사용하여 매핑한다.
- 기존 컬럼명 및 폼명을 임의로 변경하지 않는다.
- `security` 패키지는 로그인 구현 단계까지 빈 상태로 유지한다. Spring Security 사용 여부는 추후 결정한다.

## 5. 데이터베이스 관리 원칙

- 확정된 15개 테이블, 컬럼, 데이터 타입, PK, FK 및 제약조건을 임의로 변경하지 않는다.
- `meal_time`과 `start_time`은 Oracle `TIMESTAMP` 기준으로 다루며, `updated_at`은 수정 시 갱신한다.
- DB의 `ON DELETE CASCADE` 및 `ON DELETE SET NULL`에 의존하지 않는다. Entity에서도 `CascadeType.REMOVE` 및 `orphanRemoval=true`를 사용하지 않는다.
- 연관 데이터 삭제는 Service의 `@Transactional` 안에서 자식 데이터를 먼저 삭제한 뒤 부모 데이터를 삭제한다 (`meal_diary_foods → meal_diaries`, `recipe_ingredients → recipes`, `exercise_set_records → exercise_diaries`, `exercise_routine_items → exercise_routines`).
- 다른 데이터에서 참조 중인 음식(`member_foods`, `meal_diary_foods`, `recipe_ingredients` 참조)과 운동(`exercise_diaries`, `exercise_routine_items` 참조)의 물리 삭제를 제한하며, 공용 기준정보는 임의로 삭제하지 않는다.
- 회원 탈퇴 시 연관 데이터 처리 방식과 회원의 물리 삭제 또는 상태 변경 여부는 사용자와 협의 후 결정한다.
- 식단 영양값 스냅샷은 기록 당시 계산한 영양값을 저장하여 원본 음식 정보가 변경되어도 과거 기록을 유지하는 방식이다. 별도 라이브러리는 필요하지 않으며, 적용 여부는 사용자의 확정 후 구현한다. 기존 영양정보 컬럼은 유지한다.

## 6. 프론트엔드 구현 원칙

8개 주요 테마, 6개 하위 테마 및 별도 회원 관리 구조를 유지한다.

| 주요 테마 | 기본 테이블 | 하위 테이블 |
| --- | --- | --- |
| 건강 목표 | health_goals | - |
| 신체 측정 | body_measurements | - |
| 음식 | foods | member_foods |
| 식단 기록 | meal_diaries | meal_diary_foods |
| 수분 섭취 | water_intakes | - |
| 레시피 | recipes | recipe_ingredients |
| 운동 기록 | exercise_diaries | exercises, exercise_set_records |
| 운동 루틴 | exercise_routines | exercise_routine_items |

회원 관리(`members`)는 주요 테마와 별도로 구성한다.

- 15개 테이블을 각각 독립적인 주요 메뉴로 표시하지 않는다.
- 전체조회, 상세조회, 등록, 수정, 삭제 화면을 기본으로 구성하고, 각 테마의 CRUD 컴포넌트 네이밍(`List`, `Detail`, `Create`, `Update`, `Delete`) 규칙을 유지한다.
- 식단과 운동은 개인 기록을 중심으로 구성하고 기존 음식·운동을 선택하거나 없는 항목을 등록할 수 있도록 한다.
- 공용으로 등록된 음식과 운동은 다른 회원도 사용할 수 있도록 하며 작성자 정보(`created_by_member_id`)는 일반 사용자 화면에 표시하지 않는다.
- 기존 로그인 관련 프론트엔드 파일을 유지한다.

## 7. 로그인 및 인증

- 회원가입, 로그인, 로그아웃 및 접근 권한 제어는 HEALTHMATE의 기본 CRUD와 Query Method를 활용한 부가 기능 구현이 완료된 이후 진행한다.
- 앞선 구현 단계에서는 테스트용 임시 `member_id`를 기준으로 동작을 검증하며, 인증 단계에서 로그인된 회원 식별자 기반 관리 및 소유권 검증으로 전환한다.
- Spring Security 또는 직접 구현한 세션 기반 인증 중 선택은 로그인 개발 단계에서 결정한다.
- 비밀번호는 평문으로 저장하지 않고 해시로 저장하며, 프론트엔드의 접근 제한만으로 인증 및 권한 검증을 대체하지 않는다.

## 8. 개발 순서

1. 15개 테이블 기본 CRUD 구현 (테이블별 전체조회 → 상세조회 → 등록 → 수정 → 삭제 완료 후 다음 테이블 진행)
2. Repository Query Method를 활용한 검색, 조건 조회 및 부가 기능 구현
3. 회원가입, 로그인, 로그아웃 및 접근 권한 제어 구현
4. HEALTHMATE 통합 검증 및 개발 완료
5. 독립적인 Python/FastAPI AI 에이전트 프로젝트 개발
6. React와 AI 에이전트 연결 및 최종 통합 검증

AI 에이전트는 HEALTHMATE 개발이 완료된 이후 별도 프로젝트로 개발한다. Spring Boot 및 Oracle DB와 직접 연결하지 않으며, 개발 완료 후 React 화면과 연결한다. 앞 단계가 완료되기 전에 다음 단계의 기능을 임의로 구현하지 않는다.

## 9. 작업 결과 보고

작업 완료 후 수정한 파일, 변경 내용, 추가로 필요한 라이브러리 및 설정, 개발자가 직접 진행할 작업, 미검증 사항을 구분하여 안내한다. 실행하지 않은 테스트를 성공했다고 보고하지 않는다.
