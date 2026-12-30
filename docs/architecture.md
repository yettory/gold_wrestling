# 아키텍처

## 1. 저장소 구조

프론트엔드와 백엔드를 하나의 저장소에서 관리하되, 빌드는 각각 독립적으로 수행한다.

```
gold_wrestling/
├── backend/             # Spring Boot API 서버 (Gradle 단일 모듈)
├── frontend/            # React 관리자 화면 (Vite)
├── docs/                # 요구사항·아키텍처·DB 문서
├── docker-compose.yml   # 로컬 PostgreSQL
├── .env.example         # 로컬 환경변수 예시 (.env 는 Git 제외)
└── .nvmrc               # 프론트엔드 Node 버전 (24)
```

## 2. 기술 스택 및 버전

| 구분 | 기술 | 버전 | 비고 |
|---|---|---|---|
| Backend | Java | 21 | Gradle Toolchain + Daemon JVM 조건으로 고정 |
| | Spring Boot | 4.2.1 | |
| | Gradle (Wrapper) | 9.9.4 | |
| | Spring Data JPA (Hibernate) | Boot 관리 (7.4.x) | |
| | Spring Security | Boot 관리 | |
| | Validation | Boot 관리 | |
| | Flyway | Boot 관리 (12.11.x) | `spring-boot-starter-flyway` + `flyway-database-postgresql` |
| | Lombok | Boot 관리 (1.18.x) | |
| | springdoc-openapi | 3.3.1 | Spring Boot 4.x 대응 라인 |
| Frontend | Node | 24 LTS | `.nvmrc`, `package.json` engines |
| | React | 19.3.x | |
| | TypeScript | 7.1.x | create-vite 공식 템플릿 기준 |
| | Vite | 8.4.x | |
| | Tailwind CSS | 4.3.x | `@tailwindcss/vite` 플러그인, 별도 설정 파일 없음 |
| | Lint | oxlint | create-vite 공식 템플릿 기준 |
| Database | PostgreSQL | 18.7 | Docker Compose (로컬) |

Boot가 관리하는 라이브러리는 버전을 직접 지정하지 않는다.

## 3. 백엔드 구조

```
com.goldwrestling.admin
├── GoldWrestlingApplication
├── global/                  # 여러 도메인이 공유하는 것만 둔다
│   ├── config/              # SecurityConfig, OpenApiConfig
│   └── error/               # GlobalExceptionHandler
└── {domain}/                # 상세 기획 확정 후 추가
    ├── controller/          # HTTP 요청/응답 처리, DTO 변환 진입점
    ├── service/             # 비즈니스 로직, 트랜잭션 경계
    ├── repository/          # Spring Data JPA Repository
    ├── entity/              # JPA Entity
    └── dto/                 # API 요청/응답 모델 (XxxRequest, XxxResponse)
```

### 계층 원칙

- **Controller**: 요청 검증(@Valid), Service 호출, 응답 DTO 반환. 비즈니스 로직을 두지 않는다.
- **Service**: 비즈니스 로직과 트랜잭션. 구현체가 하나뿐이면 인터페이스를 만들지 않는다.
- **Repository**: 데이터 접근만 담당한다.
- Entity를 API 응답으로 직접 노출하지 않고 DTO로 변환한다.
- 도메인 간 참조가 필요하면 상대 도메인의 Service를 통해 접근한다.

### 오류 응답

Spring 표준 `ProblemDetail`(RFC 9457) 형식을 사용한다. Validation 오류는 `errors` 배열에 필드별 메시지를 포함한다.

## 4. 보안 (현재 상태)

인증/인가 방식은 **미정**이다. 결정 전까지 아래 최소 설정만 적용한다.

- 모든 요청은 인증 필요 → 현재 로그인 수단이 없으므로 모든 API는 403으로 차단된다.
- Spring Boot 기본 계정 자동 생성(`UserDetailsServiceAutoConfiguration`)은 비활성화했다.
- 세션/토큰, CSRF, CORS 등 세부 정책은 인증 방식 결정 시 함께 정한다. (현재는 Spring Security 기본값)
- `local` 프로파일에서만 Swagger(`/swagger-ui.html`, `/v3/api-docs`)를 허용·활성화한다.

## 5. 환경 구성

| 항목 | 방식 |
|---|---|
| 프로파일 | 명시적 지정 필수. 로컬은 `local` (`./gradlew bootRun`은 자동 지정) |
| 환경변수 | 루트 `.env`를 docker compose와 Spring Boot(`spring.config.import`)가 공유 |
| `.env` 위치 탐색 | `../.env`, `./.env` 순으로 확인 → `backend/`·루트 어느 쪽에서 실행해도 동작 |
| 프론트 → 백엔드 | Vite dev server 프록시 `/api` → `http://localhost:8080` |

## 6. 로컬 포트

| 서비스 | 주소 |
|---|---|
| Frontend (Vite) | http://localhost:5173 |
| Backend (Spring Boot) | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| PostgreSQL | 127.0.0.1:15433 |
