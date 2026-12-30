# 데이터베이스

> 상태: **테이블 설계 미확정**
> 상세 기획이 확정되기 전까지 테이블·컬럼·관계를 이 문서나 마이그레이션에 임의로 추가하지 않는다.

## 1. 로컬 개발 DB

| 항목 | 값 |
|---|---|
| DBMS | PostgreSQL 18.7 (Docker 이미지 `postgres:18.7`) |
| Compose 프로젝트 | `gold-wrestling` |
| 컨테이너 | `gold-wrestling-postgres` |
| 포트 | `127.0.0.1:15433` → 컨테이너 `5432` (로컬호스트에서만 접근) |
| DB 이름 | `gold_wrestling` |
| 계정/비밀번호 | 루트 `.env`의 `DB_USERNAME`, `DB_PASSWORD` (Git 제외) |
| Timezone | `Asia/Seoul` (컨테이너 TZ 및 PostgreSQL `timezone` 설정) |
| Encoding | UTF8 |
| 데이터 저장 | Named Volume `gold-wrestling-postgres-data` |

### 실행 / 중지

```bash
docker compose up -d          # 기동
docker compose ps             # 상태 확인 (healthy)
docker compose stop           # 중지 (데이터 유지)
docker compose down           # 컨테이너 삭제 (데이터 유지)
docker compose down -v        # 컨테이너 + 볼륨 삭제 (로컬 데이터 초기화, 주의)
```

### 접속

```bash
# 컨테이너 내부 psql (비밀번호 입력 불필요)
docker exec -it gold-wrestling-postgres sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

> 컨테이너의 `POSTGRES_USER`/`POSTGRES_PASSWORD`는 **볼륨이 처음 생성될 때만** 적용된다.
> `.env`의 계정 정보를 바꿨다면 `docker compose down -v`로 볼륨을 초기화해야 반영된다.

## 2. 스키마 관리 (Flyway)

- 스키마 변경은 **Flyway 마이그레이션으로만** 한다. (`spring.jpa.hibernate.ddl-auto=validate`)
- 위치: `backend/src/main/resources/db/migration`
- 파일명: `V{버전}__{설명}.sql` (예: `V1__create_xxx.sql`) — 버전은 순차 증가
- **이미 적용(공유)된 마이그레이션 파일은 수정하지 않는다.** 변경은 새 버전 파일로 추가한다.
- 마이그레이션에 실제 회원 데이터 등 개인정보를 넣지 않는다.

현재 마이그레이션: **없음**

## 3. 테이블

미정 — 기능별 상세 기획 확정 후 작성한다.

## 4. 공통 규칙

미정 — 첫 테이블 설계 시 함께 결정한다. (예: 명명 규칙, PK 타입, 생성/수정 일시 컬럼, 삭제 정책, 시간 타입)
