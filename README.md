# HeavyOrder Backend

> 중장비(건설기계) 정비 업계를 위한 B2B 플랫폼 백엔드 API 서버

공업사, 부품사, 장비기사 세 유형의 사용자를 연결하는 서비스로,
부품 주문, 수리 예약, 재고 관리 등 정비 업무 전반을 디지털화합니다.

---

## 기술 스택

| 분류 | 기술 |
|------|------|
| Language | Java 21 |
| Framework | Spring Boot 4.0.1 |
| ORM | Spring Data JPA (Hibernate) |
| Security | Spring Security + Session 기반 인증 |
| DB | PostgreSQL 16 + PostGIS 3.4 |
| Migration | Flyway |
| Test | JUnit 5, Testcontainers (PostGIS) |
| Build | Gradle |
| Deploy | Docker (멀티스테이지 빌드), Railway |

---

## 주요 기능

### 회원 (3가지 역할)
- **공업사 (REPAIR_SHOP)**: 중장비 수리 업체. 부품 주문, 고객 관리, 재고 관리 수행
- **부품사 (SUPPLIER)**: 부품 공급 업체. 부품 등록, 주문 접수 및 상태 관리 수행
- **장비기사 (DRIVER)**: 중장비 운전자. 공업사에 수리 예약 요청

### 인증 (Auth)
- 역할별 회원가입 (`/auth/sign-up/machine-driver`, `/repair-shop`, `/supplier-company`)
- 세션 기반 로그인 / 로그아웃

### 부품 주문 (Order)
- 공업사가 부품사의 부품을 주문
- 주문 목록 조회 및 주문 취소

### 공급사 주문 관리 (Supplier Order)
- 부품사가 접수된 주문 목록 조회
- 주문 상태 변경 (승인 / 배송 중 / 완료 등)

### 수리 예약 (Reservation)
- 장비기사가 공업사에 수리 예약 등록
- 공업사의 예약 목록 / 상세 조회 및 상태 변경 (승인 / 완료)
- 장비기사 본인의 예약 내역 조회 및 취소

### 재고 관리 (Inventory)
- 공업사가 보유 부품을 재고로 등록
- 재고 목록 검색, 입고(+), 소모(-) 처리
- 부족 재고 여부 반환

### 부품 카탈로그 (Parts)
- 부품사가 판매 부품 등록
- 전체 부품 목록 조회 및 이름/공급사 검색
- 부품 상세 정보 조회

### 고객 관리 (Customer)
- 공업사가 단골 고객(장비기사) 등록 및 목록 관리
- 고객 정보 수정

---

## 프로젝트 구조

```
src/main/java/kr/co/heavyorder/api/
├── domain/          # 핵심 도메인 엔티티 (Member, Product, Reservation 등)
├── application/     # 비즈니스 로직 서비스 레이어
├── infra/           # Repository (JPA)
└── web/
    ├── controller/  # REST API 컨트롤러
    └── dto/         # 요청/응답 DTO
```

레이어드 아키텍처를 적용하여 Controller → Service → Repository 구조로 관심사를 분리했습니다.

---

## API 응답 형식

모든 API는 공통 응답 포맷 `ApiResponse<T>`를 사용합니다.

```json
{
  "message": "요청이 성공적으로 처리되었습니다.",
  "data": { ... }
}
```

---

## 실행 방법

### 로컬 개발 환경 (PostgreSQL + PostGIS)

```bash
docker compose up -d     # PostGIS 컨테이너 실행 (localhost:5432, DB/계정/비밀번호: heavyorder)
./gradlew bootRun        # Flyway가 스키마(db/migration)와 테스트 데이터(db/seed)를 적용
```

기본 포트: `http://localhost:8080`

- 스키마는 Flyway 마이그레이션으로만 변경합니다. 새 변경은 `src/main/resources/db/migration/V{n}__설명.sql`로 추가합니다.
- `db/seed`의 테스트 데이터는 로컬/dev 프로필에서만 적용되고, 운영(prod)에는 적용되지 않습니다.
- DB를 초기화하려면 `docker compose down -v` 후 다시 실행합니다.
- DB 이미지는 amd64/arm64를 모두 지원하는 `imresamu/postgis:16-3.4`를 사용합니다. Apple Silicon에서도 에뮬레이션 없이 네이티브로 실행됩니다.
- 예전 `postgis/postgis` 이미지로 만든 볼륨이 남아 있다면 `docker compose down -v`로 지우고 다시 실행합니다. (OS 라이브러리 버전이 달라 정렬 규칙 경고가 날 수 있음)

### 테스트

```bash
./gradlew test           # Docker 필요 (Testcontainers가 PostGIS 컨테이너를 띄움)
```

### Docker 빌드 및 실행

```bash
docker build -t heavyorder-backend .
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e PGHOST=... \
  -e PGPORT=5432 \
  -e PGDATABASE=... \
  -e PGUSER=... \
  -e PGPASSWORD=... \
  heavyorder-backend
```

운영 DB에는 PostGIS 확장이 설치되어 있어야 합니다 (`V1__init.sql`의 `CREATE EXTENSION`에 권한 필요).

### 성능 측정 (근처 정비소 검색)

```bash
./gradlew bootJar
docker compose --profile perf up -d    # DB + 측정용 앱 컨테이너 (힙 2GB 고정, SQL 로그 끔)
docker compose exec -T db psql -U heavyorder -d heavyorder -v count=10000 < perf/data/seed-repair-shops.sql
perf/run-nearby.sh baseline-10k-vu50 50  # 워밍업 30초 + 측정 60초, 3회 반복
```

- `perf/data/seed-repair-shops.sql`은 **성능 측정용 가짜 데이터**를 만듭니다. 로컬 측정 DB에서만 실행합니다.
- PostGIS 방식의 "GiST 인덱스 없음/있음" 측정은 `perf/sql/location-index-drop.sql`, `perf/sql/location-index-create.sql`로 인덱스를 끄고 켭니다.
- 측정 환경, 절차, 결과는 [docs/performance.md](docs/performance.md)에 정리합니다.
- 세 방식(기존 / PostGIS 인덱스 없음 / PostGIS + GiST)을 한 번에 재려면 `perf/run-compare.sh`를 사용합니다. 절차는 [docs/performance.md 10장](docs/performance.md#10-측정-방법-재현-절차)을 참고합니다.

---

## 정비소 위치 검색 성능 개선

**문제** 근처 정비소 검색(`GET /driver/repair-shops`)이 정비소 **전체**를 JPA 엔티티로 불러온 뒤 Java(Haversine)로 거리를 계산하고 반경으로 걸렀습니다. 정비소 10만 건이면 요청마다 10만 행(27.93 MB)을 DB에서 앱으로 옮기고 엔티티로 만들어, 힙 2GB에서 GC 정지가 측정 시간의 절반에 가까웠습니다.

**결정** 반경 필터와 거리순 정렬을 DB로 옮겼습니다. PostgreSQL + PostGIS의 `geography` 컬럼에 GiST 공간 인덱스를 걸고, `ST_DWithin`(반경) + `<->`(거리순) 네이티브 쿼리로 필요한 5개 컬럼만 조회합니다. 기존 결과를 바꾸지 않도록 거리는 구체 기준으로 계산하며, 응답 형식과 내용은 그대로입니다.

**결과** (정비소 10만 건, 반경 5km, VU 10, 같은 세션에서 기존 방식과 비교, 3회 중간값)

| 지표 | 기존 | PostGIS + GiST |
|---|---|---|
| p95 | 811.6 ms | 121.7 ms |
| 처리량 (RPS) | 16.2 | 119.0 |
| 요청당 DB → 앱 전송량 | 27.93 MB | 831.8 KB |

측정 환경, 방식별(인덱스 없음 포함) 결과, EXPLAIN, 해석과 한계는 [docs/performance.md](docs/performance.md)에 있습니다. 로컬 실행은 [실행 방법](#실행-방법), 측정 재현은 [성능 측정](#성능-측정-근처-정비소-검색)을 참고하세요.

---

## 주요 설계 포인트

- **세션 기반 인증**: Spring Security와 HTTP Session을 활용하여 로그인 상태를 유지하며, `LoginCheckInterceptor`로 인증이 필요한 API를 보호합니다.
- **역할 기반 접근 제어**: 각 Controller에서 `RoleType`을 검사하여 역할에 맞지 않는 요청을 차단합니다.
- **공통 응답 포맷**: `ApiResponse<T>` 래퍼를 통해 일관된 API 응답 구조를 유지합니다.
- **BaseTimeEntity**: 모든 엔티티에 `createdAt`, `updatedAt`을 자동 기록합니다.
- **멀티스테이지 Docker 빌드**: 빌드 이미지와 런타임 이미지를 분리하여 최종 이미지 크기를 최소화합니다.
