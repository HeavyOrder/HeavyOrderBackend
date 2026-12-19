# 위치 검색 성능 측정

근처 정비소 검색(`GET /driver/repair-shops`)의 성능을 같은 데이터, 같은 부하 조건에서 재고 방식별로 비교한다.
이 문서의 숫자는 모두 아래 환경에서 실제로 실행해 얻은 값이다. 회차별 원자료는 [`perf/results/`](../perf/results/)에 있다.

## 1. 측정 대상

| 방식 | 설명 | 측정 PR |
|---|---|---|
| **baseline** (기존 방식) | `role=REPAIR_SHOP` 회원 **전체**를 JPA 엔티티로 조회 → Java(Haversine, `GeoUtils`)로 거리 계산 → 반경 필터 → 거리순 정렬 | #89 |
| **PostGIS** (#91에서 전환, 측정 예정) | `members.location`(geography) 네이티브 쿼리: `ST_DWithin` 반경 필터 → `<->` 거리순 정렬 → `ST_Distance` 거리, 필요한 컬럼만 프로젝션. 거리는 구체 기준(`use_spheroid=false`)으로 기존과 결과를 맞춤. GiST 인덱스 없음/있음 두 조건으로 측정 | 다음 PR |

- API: `GET /driver/repair-shops?lat=&lng=&radius=` (세션 인증 + DRIVER 역할 필요)
- 응답: 반경 안의 정비소 전체 (페이지네이션 없음)

## 2. 측정 환경

| 항목 | 값 |
|---|---|
| 머신 | Apple M4 Pro (12코어: 성능 8 + 효율 4), 메모리 24GB |
| OS | macOS 26.6.2 |
| Docker | Docker Desktop 4.73.0 (Engine 29.4.3), VM 할당 CPU 12개 / 메모리 7.75GiB |
| DB | PostgreSQL 16.4 + PostGIS 3.4.3, **arm64 네이티브 PostGIS 이미지** `imresamu/postgis:16-3.4` (digest `sha256:6da7596991…`), 기본 설정(`shared_buffers=128MB`) |
| 앱 실행 | **DB와 같은 Docker 네트워크의 컨테이너**에서 실행 (`docker compose --profile perf`) |
| JVM | Eclipse Temurin 21.0.9 (`eclipse-temurin:21.0.9_10-jre-noble`), **힙 `-Xms2g -Xmx2g` 고정**, G1 GC |
| 앱 | Spring Boot 4.0.1, Hibernate 7.2.0, HikariCP 기본 풀(10), Tomcat 기본 스레드(200), SQL 로그 끔 |
| 부하 도구 | k6 v2.4.0 (호스트 macOS에서 실행) |

환경을 이렇게 정한 이유:
- **arm64 네이티브 DB 이미지**: 공식 `postgis/postgis`는 amd64만 있어 Apple Silicon에서 에뮬레이션으로 돈다. DB에서 계산하는 방식만 불리해지므로 네이티브 이미지로 바꿨다. (#87)
- **앱도 Docker 안에서 실행**: 앱을 호스트에서 돌리면 DB 조회 결과(10k 건 기준 요청당 약 2.7MB)가 Docker Desktop 포트 포워딩(`com.docker.backend`)을 거치며 그 자체가 병목이 된다. 같은 1만 건, VU 50에서 호스트 실행 RPS 51 / 컨테이너 실행 RPS 214로, 호스트 실행은 기존 코드가 아니라 Docker Desktop 네트워크를 재고 있었다. 이 차이도 전체 행을 가져오는 기존 방식에만 불리하므로 앱을 DB와 같은 네트워크에 둔다. (호스트 실행 수치는 진단용 단발 측정이라 결과 표에 넣지 않는다.)
- **힙 2GB 고정**: 측정마다 같은 조건을 쓰기 위함이며, 기존 방식의 메모리 문제를 가리지 않도록 일부러 키우지 않았다.
- 전용 측정 머신이 아니라 개발용 노트북이다. 측정 중 IDE 등 다른 앱이 켜져 있었다.

## 3. 측정 조건

**데이터** (`perf/data/seed-repair-shops.sql`, 성능 측정용 가짜 데이터)

| 규모 | 측정용 정비소 | 기존 seed 정비소 | 검색 대상 합계 |
|---|---|---|---|
| 1만 | 10,000 | 10 | 10,010 |
| 10만 | 100,000 | 10 | 100,010 |

- 분포: 서울 6개 권역 약 41%, 경기·인천 약 33%, 지방 12개 도시 약 26% (권역 중심에서 정규분포)
- `setseed(0.42)`로 고정해 다시 적재해도 같은 좌표가 나온다.

**부하** (`perf/k6/nearby-repair-shops.js`)

| 항목 | 값 |
|---|---|
| 검색 좌표 | 서울 8곳(강남역, 서울역, 잠실역, 홍대입구역, 여의도역, 노원역, 구로디지털단지역, 마곡나루역) 중 요청마다 무작위 |
| 반경 | 5km |
| VU(동시 사용자) | 10, 50 |
| 시간 | 워밍업 30초(집계 제외) → 측정 60초 |
| 요청 방식 | think time 없이 연속 요청 (closed model) |
| 반복 | 조합마다 **앱 재시작 후 3회**, 표의 값은 3회의 **중간값** (지표별로 따로 중간값) |

## 4. 결과

> 지연 시간 단위는 ms. RPS = 측정 구간(60초) 동안 완료된 요청 수 / 60. 측정 종료 시점에 진행 중이던 요청(최대 VU 수만큼)도 끝나면 포함된다.
> GC 정지 비율 = GC로 애플리케이션이 멈춘 시간 합 / GC 집계 구간 길이. GC 집계 구간은 워밍업이 끝난 시점부터 k6 종료까지(61~66초)다.

| 방식 | 데이터 | VU | p50 | p95 | p99 | RPS | 실패율 | 응답 정비소 수(평균) | 응답 크기(평균) | GC 정지 비율 | Full GC 횟수 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| baseline | 1만 | 10 | 41.0 | 57.9 | 70.1 | 224.4 | 0.00% | 621 | 111 KB | 5.2% | 0 |
| baseline | 1만 | 50 | 219.5 | 392.8 | 463.5 | 214.4 | 0.00% | 621 | 111 KB | 6.0% | 0 |
| baseline | 10만 | 10 | 952.4 | 1249.9 | 1396.0 | 10.1 | 0.00% | 6,313 | 1,141 KB | 46.5% | 71 |
| baseline | 10만 | 50 | 6016.2 | 8570.5 | 10545.4 | 8.4 | 0.00% | 6,324 | 1,144 KB | 52.5% | 81 |

<details>
<summary>회차별 값</summary>

| 조합 | 회차 | p50 | p95 | p99 | RPS |
|---|---|---|---|---|---|
| baseline 1만 VU10 | 1 / 2 / 3 | 41.0 / 42.8 / 39.9 | 57.9 / 64.0 / 57.5 | 68.5 / 80.9 / 70.1 | 224.4 / 214.1 / 228.4 |
| baseline 1만 VU50 | 1 / 2 / 3 | 217.6 / 219.5 / 226.5 | 381.4 / 413.5 / 392.8 | 454.9 / 567.4 / 463.5 | 222.5 / 210.9 / 214.4 |
| baseline 10만 VU10 | 1 / 2 / 3 | 952.4 / 910.2 / 1036.3 | 1249.9 / 1205.0 / 1318.8 | 1367.1 / 1396.0 / 1605.9 | 10.1 / 10.6 / 9.4 |
| baseline 10만 VU50 | 1 / 2 / 3 | 6089.6 / 5781.6 / 6016.2 | 8570.5 / 8396.4 / 8653.5 | 10385.7 / 10545.4 / 10963.6 | 8.2 / 8.8 / 8.4 |

</details>

- 모든 조합에서 실패(HTTP 오류, 타임아웃)와 OutOfMemoryError는 없었다. 앱 로그의 ERROR 줄도 0건.
- 측정 구간 중간의 컨테이너 CPU(`docker stats`, 100% = 1코어): 앱 1만 건 690~920%, 10만 건 870~930% / DB 1만 건 245~270%, 10만 건 64~104%

## 5. 분석: baseline의 병목

**1) 요청 1건의 시간 대부분은 DB 실행이 아니라 "전체 행을 앱으로 가져와 엔티티로 만드는" 데 쓰인다** (10만 건, 부하 없이 단일 요청)

| 측정 | 값 |
|---|---|
| 전체 조회 쿼리의 DB 실행 시간 (`EXPLAIN ANALYZE`, Seq Scan) | 20.9 ms |
| 쿼리 결과 크기 (`pg_column_size` 합) | 27 MB / 요청 |
| API 응답 시간, 강남역 반경 5km (응답 8,959건, 1.6MB) | 279.8 ms (15회 중간값) |
| API 응답 시간, 반경 0.01km (응답 0건, 41B) | 279.2 ms (15회 중간값) |

- 반경을 줄여 응답을 0건으로 만들어도 시간이 같다. → **JSON 직렬화와 응답 전송은 병목이 아니다.**
- DB 실행은 약 21ms(약 7.5%)다. 나머지 약 260ms는 27MB 결과의 JDBC 전송, 10만 개 `Member` 엔티티 생성과 영속성 컨텍스트 스냅샷, 10만 번의 Haversine 계산이 차지한다.
  이 안에서 JDBC 전송과 엔티티 생성을 더 쪼개 재지는 못했다.

**2) 동시 요청이 늘면 메모리(GC)가 병목이 된다**
- 10만 건에서는 측정 시간의 46~53%가 GC 정지였고, GC 집계 구간(약 1분) 동안 Full GC가 71~84회 발생했다. 요청마다 10만 개 엔티티를 만들고 버리기 때문에 힙 2GB가 계속 가득 찬다.
- VU를 10 → 50으로 늘리자 RPS가 10.1 → 8.4로 오히려 떨어졌고 p95는 1.2초 → 8.6초가 됐다. 처리량은 늘지 않고 대기열과 GC만 늘어난다.
- OOM은 나지 않았지만, 힙을 줄이거나 데이터가 더 늘면 OOM 위험이 있다.

**3) 1만 건에서는 앱 CPU 처리량(약 220 RPS)이 한계다**
- VU 10과 50의 RPS가 약 220으로 같고, VU 50에서는 지연 시간만 늘었다(p50 41 → 220ms). 앱 CPU가 690~920%로 포화 상태다.

**정리**: 기존 방식의 비용은 "반경 안의 정비소 수"가 아니라 **"전체 정비소 수"에 비례**한다. 데이터가 1만 → 10만(10배)일 때 VU 10 기준 p50은 41 → 952ms(23배), RPS는 224 → 10(1/22)이 됐다.

## 6. 측정 방법 (재현 절차)

```bash
# 0) 측정용 앱 jar 빌드, DB + 측정용 앱 컨테이너 실행
./gradlew bootJar
docker compose --profile perf up -d

# 1) 데이터 적재 (기존 측정용 데이터는 지우고 다시 넣는다)
docker compose exec -T db psql -U heavyorder -d heavyorder -v count=10000 < perf/data/seed-repair-shops.sql

# 2) 측정: 앱 재시작 → (워밍업 30초 + 측정 60초) × 3회, 결과는 perf/results/baseline/
perf/run-nearby.sh baseline-10k-vu10 10
perf/run-nearby.sh baseline-10k-vu50 50

# 3) 10만 건으로 바꿔 반복
docker compose exec -T db psql -U heavyorder -d heavyorder -v count=100000 < perf/data/seed-repair-shops.sql
perf/run-nearby.sh baseline-100k-vu10 10
perf/run-nearby.sh baseline-100k-vu50 50
```

`perf/run-nearby.sh`가 회차마다 남기는 파일:

| 파일 | 내용 |
|---|---|
| `{라벨}.json` | k6 측정 구간 요약 (p50/p95/p99, RPS, 실패율, 응답 건수, 요청당 수신 바이트) |
| `{라벨}.gc.json` | 측정 구간 GC 정지 요약 (`perf/tools/gc_summary.py`, GC 로그는 `perf/logs/gc.log`) |
| `{라벨}.app.txt` | 측정 중 앱 로그의 ERROR / OutOfMemoryError 줄 수, 예외 종류 |
| `{라벨}.stats.txt` | 측정 구간 중간의 컨테이너 CPU/메모리 |

k6만 따로 돌릴 때: `k6 run -e VUS=50 -e RADIUS_KM=5 -e WARMUP=30s -e DURATION=60s perf/k6/nearby-repair-shops.js`

**PostGIS 측정 시 GiST 인덱스 끄고 켜기**

`members.location` GiST 인덱스는 Flyway `V3__add_members_location_gist_index.sql`로 만들어진다. "인덱스 없음" 조건은 측정 전에 인덱스를 지우고, 끝나면 반드시 다시 만든다.
(Flyway는 적용 이력만 확인하므로 인덱스를 지워도 앱 기동에는 영향이 없다. `ANALYZE`까지 같이 실행한다)

```bash
# 인덱스 끄기 -> 측정
docker compose exec -T db psql -U heavyorder -d heavyorder < perf/sql/location-index-drop.sql
perf/run-nearby.sh postgis-noindex-10k-vu10 10 3 perf/results/postgis

# 인덱스 켜기 -> 측정
docker compose exec -T db psql -U heavyorder -d heavyorder < perf/sql/location-index-create.sql
perf/run-nearby.sh postgis-gist-10k-vu10 10 3 perf/results/postgis

# 현재 인덱스 상태 확인
docker compose exec -T db psql -U heavyorder -d heavyorder -c "SELECT indexname FROM pg_indexes WHERE tablename = 'members';"
```

## 7. 한계

- 로컬 노트북 한 대에서 k6, 앱, DB가 CPU를 나눠 쓴다. 절대값보다 **같은 환경에서의 방식 간 비교**에 의미가 있다.
- 실제 운영처럼 앱과 DB가 별도 호스트에 있으면 네트워크 전송 비용이 추가된다. 전체 행을 가져오는 baseline에 더 불리한 요소지만 여기서는 재지 않았다.
- 세션 하나를 모든 VU가 같이 쓴다. 로그인 부하와 세션 생성 비용은 포함하지 않는다.
- 즐겨찾기가 없는 기사 계정으로 측정했다. 즐겨찾기 조회 쿼리는 실행되지만 결과는 0건이다.

## 8. 다음 단계

- **PostGIS 방식 측정**: baseline과 완전히 같은 조건(같은 데이터, 반경 5km, 같은 응답 건수, 1만/10만 × VU 10/50, 3회 중간값)으로 "GiST 없음 / GiST 있음"을 측정해 4장 표에 행을 추가한다.
- **거리 계산 기준 (구체 → 타원체)**: 현재는 기존 결과를 바꾸지 않기 위해 구체 기준(`use_spheroid=false`)으로 계산한다. geography 기본값인 WGS84 타원체가 더 정확하지만, 실측 시 구체와 최대 0.24%(반경 5km 안 최대 11.76m, 50km 안 최대 117.37m) 차이가 나서 반경 경계의 정비소와 `distanceKm` 값이 바뀐다. 결과가 바뀌는 변경이라 별도로 결정한다.
- **결과 수 제한 / 페이지네이션**: 클라이언트가 `radius` 없이 호출해 기본 50km가 적용되고 결과를 전부 렌더링한다. 응답 형식과 화면 동작이 바뀌는 결정이라 클라이언트와 함께 검토한다. (#92)
