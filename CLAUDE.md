# CLAUDE.md

레슬링 체육관 운영 관리자용 웹 애플리케이션 (사용자: 관장·코치). 회원 셀프 예약이 아닌, 관장이 회원과 소통하며 수업을 배정·조정하는 관리자 중심 시스템이다.

## 현재 단계와 핵심 제약

- **초기 환경 구성 단계.** 상세 기획이 확정되지 않았다.
- **확정되지 않은 비즈니스 기능, 도메인 패키지, DB 테이블, 마이그레이션을 임의로 만들지 않는다.** 필요하면 먼저 사용자에게 확인한다.
- 요구사항/설계 문서(`docs/`)에도 미확정 내용을 추측해서 채우지 않는다. 미정은 `미정`으로 둔다.
- 인증/인가 방식(세션·토큰·stateless 등)은 미정이다. `SecurityConfig`의 정책을 임의로 확정하지 않는다.

## 구조

- `backend/` Spring Boot 4.2.1, Java 21, Gradle 9 (단일 모듈), 패키지 `com.goldwrestling.admin`
- `frontend/` React 19, TypeScript 7, Vite 8, Tailwind CSS 4, oxlint, Node 24
- `docs/` requirements.md, architecture.md, database.md
- `docker-compose.yml` 로컬 PostgreSQL 18 (`gold-wrestling-postgres`, 127.0.0.1:15433)

## 명령어

```bash
docker compose up -d                      # 로컬 DB (루트)
cd backend && ./gradlew build             # 빌드+테스트 (DB 실행 필요)
cd backend && ./gradlew bootRun           # 실행 (local 프로파일 자동)
cd frontend && npm run build              # tsc -b + vite build
cd frontend && npm run lint               # oxlint
cd frontend && npm run dev                # :5173, /api → :8080 프록시
```

- 시스템 `JAVA_HOME`이 Java 8일 수 있다. 전역 Java 설정을 바꾸지 말 것. Gradle 데몬은 `backend/gradle/gradle-daemon-jvm.properties`로 21에서 실행된다.

## 백엔드 규칙

- 도메인 우선 패키지: `com.goldwrestling.admin.{domain}.{controller|service|repository|entity|dto}`
- 공통 요소만 `global/` (config, error)에 둔다. 한 도메인에서만 쓰는 것은 그 도메인에 둔다.
- Controller: 요청 검증·Service 호출·DTO 반환만. 비즈니스 로직 금지.
- Service: 비즈니스 로직·트랜잭션. 구현이 하나면 인터페이스/Impl 분리하지 않는다.
- Repository: 데이터 접근만.
- Entity를 API에 직접 노출하지 않는다. 요청/응답은 `XxxRequest`/`XxxResponse` DTO.
- 오류 응답은 `ProblemDetail` (GlobalExceptionHandler).
- Boot가 관리하는 의존성은 버전을 명시하지 않는다.
- 불필요한 추상화·과도한 설계를 피하고, 지금 필요하지 않은 기술/라이브러리는 도입하지 않는다(도입 전 사용자 확인).

## DB / Flyway

- 스키마는 Flyway로만 관리 (`ddl-auto=validate`). 위치 `backend/src/main/resources/db/migration`, 파일명 `V{n}__{설명}.sql`.
- 이미 적용된 마이그레이션은 수정하지 않고 새 버전을 추가한다.

## 설정 / 비밀정보

- 루트 `.env`(Git 제외)를 docker compose와 Spring Boot(`application-local.yml`의 `spring.config.import`)가 공유한다. 예시는 `.env.example`.
- 비밀번호·토큰·실제 회원 개인정보를 코드, yml, 마이그레이션, 테스트, 문서, 커밋에 넣지 않는다. `.env` 내용을 출력하거나 커밋하지 않는다.
- Swagger는 `local` 프로파일에서만 활성화·허용된다.
- 프론트 `VITE_*` 변수는 번들에 노출되므로 비밀값 금지.

## Git

- 사용자가 요청하기 전에는 commit/push 하지 않는다.
