# Gold Wrestling Admin

레슬링 체육관 운영 업무를 위한 관리자(관장·코치)용 웹 애플리케이션입니다.
프론트엔드와 백엔드를 하나의 저장소에서 관리합니다.

> 현재 단계: 초기 환경 구성. 비즈니스 기능과 DB 테이블은 상세 기획 확정 후 개발합니다.

## 구조

```
backend/     Spring Boot 4.2 (Java 21, Gradle)
frontend/    React 19 + TypeScript + Vite 8 + Tailwind CSS 4
docs/        요구사항 · 아키텍처 · DB 문서
docker-compose.yml   로컬 PostgreSQL 18
```

자세한 내용은 [docs/architecture.md](docs/architecture.md), [docs/database.md](docs/database.md), [docs/requirements.md](docs/requirements.md)를 참고하세요.

## 사전 요구사항

| 도구 | 버전 | 비고 |
|---|---|---|
| JDK | 21 | 설치만 되어 있으면 됩니다. 시스템 `JAVA_HOME`을 바꿀 필요 없음 (아래 참고) |
| Node.js | 24 LTS | `.nvmrc` 참고 (`nvm use` / `fnm use`) |
| Docker | Docker Desktop (Compose v2) | |

### Java 버전 (JAVA_HOME 변경 불필요)

- `backend/gradle/gradle-daemon-jvm.properties`에 Gradle 실행 JVM을 21로 지정했습니다.
  `JAVA_HOME`이 다른 버전(예: 8)이어도 Gradle이 설치된 JDK 21을 자동으로 찾아 데몬을 실행합니다.
- 컴파일·테스트·실행은 `build.gradle`의 Java Toolchain(21)을 사용합니다.
- 확인: `cd backend && ./gradlew --version` → `Daemon JVM: Compatible with Java 21`

## 빠른 시작

```bash
# 1. 환경변수 파일 생성 후 DB_PASSWORD 등 값 입력 (값에 따옴표 사용 금지)
cp .env.example .env

# 2. 로컬 DB 기동
docker compose up -d

# 3. 백엔드 (local 프로파일 자동 적용)
cd backend
./gradlew bootRun

# 4. 프론트엔드 (새 터미널)
cd frontend
npm install
npm run dev
```

| 서비스 | 주소 |
|---|---|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| Swagger UI (local 전용) | http://localhost:8080/swagger-ui.html |
| PostgreSQL | 127.0.0.1:15433 |

프론트엔드의 `/api/**` 요청은 Vite 프록시를 통해 백엔드(8080)로 전달됩니다.

## 주요 명령어

```bash
# Backend (backend/)
./gradlew build          # 빌드 + 테스트 (테스트는 로컬 DB 실행 필요)
./gradlew bootRun        # 실행 (기본 local 프로파일)

# Frontend (frontend/)
npm run dev              # 개발 서버
npm run build            # 타입 체크 + 프로덕션 빌드
npm run lint             # oxlint

# Database (루트)
docker compose up -d     # 기동
docker compose down      # 중지 (데이터 유지, -v 사용 시 초기화)
```

## 환경변수

루트 `.env` 하나를 docker compose와 백엔드가 함께 사용합니다. `.env`는 Git에 포함되지 않습니다.

| 변수 | 설명 | 기본값 |
|---|---|---|
| `DB_HOST` | DB 호스트 | `127.0.0.1` |
| `DB_PORT` | DB 호스트 포트 | `15433` |
| `DB_NAME` | DB 이름 | `gold_wrestling` |
| `DB_USERNAME` | DB 계정 | (필수) |
| `DB_PASSWORD` | DB 비밀번호 | (필수) |

- 백엔드는 `spring.config.import`로 `../.env`와 `./.env`를 모두 확인하므로 `backend/`와 저장소 루트 중 어디서 실행해도 동작합니다.
- 운영체제 환경변수로 지정한 값이 `.env`보다 우선합니다.
- 프론트엔드에 `VITE_` 접두사 환경변수를 추가할 경우 브라우저 번들에 그대로 노출되므로 비밀값을 넣지 마세요.

## IntelliJ IDEA

1. 저장소 루트를 열고 `backend/build.gradle`을 Gradle 프로젝트로 연결(Link Gradle Project)합니다.
2. **Settings › Build Tools › Gradle › Gradle JVM**이 JDK 21(또는 Daemon JVM criteria)인지 확인합니다.
3. `GoldWrestlingApplication` 실행 구성에서 **Active profiles: `local`** 을 지정합니다.
   (또는 VM options에 `-Dspring.profiles.active=local`)
   - Working directory는 `backend/`, 저장소 루트 어느 쪽이든 `.env`를 찾습니다.
   - 프로파일을 지정하지 않으면 DB 설정이 없어 기동에 실패합니다(의도된 동작).

## 보안 / 개인정보

- `.env`, 인증서·키 파일, DB 덤프, 회원 명단 등 데이터 파일(`*.csv`, `*.xlsx` 등)은 `.gitignore`로 제외되어 있습니다.
- 실제 회원 개인정보·비밀번호는 코드, 마이그레이션, 문서, 테스트 데이터에 포함하지 않습니다.
- 인증/인가 방식은 미정이며, 현재 모든 API는 접근이 차단되어 있습니다 (local의 Swagger만 허용).
