-- =====================================================================
-- 성능 측정용 가짜 데이터 (실제 정비소가 아님)
-- =====================================================================
-- 위치 검색(GET /driver/repair-shops) 부하 테스트를 위한 정비소 데이터를 만든다.
-- 이름, 주소, 전화번호, 좌표 모두 무작위로 만든 가짜 값이다. 로컬 측정 환경에서만 사용하고
-- 운영/dev DB에는 절대 실행하지 않는다. Flyway seed(db/seed)와도 섞지 않는다.
--
-- 실행 (로컬 docker compose DB):
--   docker compose exec -T db psql -U heavyorder -d heavyorder -v count=10000  < perf/data/seed-repair-shops.sql
--   docker compose exec -T db psql -U heavyorder -d heavyorder -v count=100000 < perf/data/seed-repair-shops.sql
--
-- 동작:
--   1. 이전에 넣은 측정용 데이터(perf-*@perf.heavyorder.test)를 지우고 count 건을 새로 넣는다. (재실행 가능)
--   2. 실제 회원가입(AuthService.signUpRepairShop)과 같은 구조로 members 한 테이블에만 넣는다.
--      role=REPAIR_SHOP, deleted=false, business_name, address, phone_number, latitude, longitude, location, bcrypt password
--      location(geography)은 앱(GeoPoints)과 같이 (x=경도, y=위도) 순서로 latitude/longitude에서 만든다.
--   3. 부하 테스트 로그인용 기사 계정 1개를 만든다. (perf-driver@perf.heavyorder.test / perf1234!)
--   4. setseed로 난수 시드를 고정해 같은 count면 같은 좌표가 만들어진다.
--
-- 좌표 분포 (가중치 합 103 기준):
--   서울 6개 권역 42 (약 41%), 경기·인천 6개 권역 34 (약 33%), 지방 12개 도시 27 (약 26%)
--   각 권역 중심에서 정규분포(표준편차 sigma_km)로 흩뿌린다. 일부 점은 바다에 떨어질 수 있다.
-- =====================================================================
\set ON_ERROR_STOP on

BEGIN;

DELETE FROM members WHERE email LIKE 'perf-%@perf.heavyorder.test';

-- 같은 세션에서 이후 random() 결과를 고정한다
SELECT setseed(0.42);

CREATE TEMP TABLE perf_region (
    name     text,
    lat      double precision,
    lng      double precision,
    sigma_km double precision,
    weight   int
) ON COMMIT DROP;

INSERT INTO perf_region (name, lat, lng, sigma_km, weight) VALUES
    -- 서울
    ('서울 강남',       37.4979, 127.0276,  3, 10),
    ('서울 도심',       37.5665, 126.9780,  3,  8),
    ('서울 영등포·구로', 37.5050, 126.8990,  3,  8),
    ('서울 송파',       37.5145, 127.1059,  3,  6),
    ('서울 노원·도봉',   37.6542, 127.0568,  3,  5),
    ('서울 강서',       37.5509, 126.8495,  3,  5),
    -- 경기·인천
    ('경기 수원',       37.2636, 127.0286,  8,  8),
    ('경기 성남·용인',   37.3200, 127.1100,  8,  6),
    ('인천',           37.4563, 126.7052,  8,  6),
    ('경기 고양·파주',   37.6584, 126.8320,  8,  5),
    ('경기 화성·평택',   37.0800, 127.0000, 10,  5),
    ('경기 의정부·남양주', 37.7000, 127.1000,  8,  4),
    -- 지방 도시
    ('부산',           35.1796, 129.0756,  6,  5),
    ('대구',           35.8714, 128.6014,  6,  4),
    ('광주',           35.1595, 126.8526,  5,  3),
    ('대전',           36.3504, 127.3845,  5,  3),
    ('울산',           35.5384, 129.3114,  5,  2),
    ('창원',           35.2280, 128.6811,  5,  2),
    ('청주',           36.6424, 127.4890,  5,  2),
    ('천안',           36.8151, 127.1139,  5,  2),
    ('전주',           35.8242, 127.1480,  5,  1),
    ('포항',           36.0190, 129.3435,  5,  1),
    ('원주',           37.3422, 127.9202,  5,  1),
    ('제주',           33.4996, 126.5312,  5,  1);

INSERT INTO members (deleted, latitude, longitude, location, created_at, updated_at,
                     address, business_name, email, password, phone_number, role)
WITH region AS (
    -- 가중치 누적 비율: 난수 u가 속한 구간의 권역을 고른다
    SELECT name, lat, lng, sigma_km,
           SUM(weight) OVER (ORDER BY name) :: double precision / SUM(weight) OVER () AS cum
    FROM perf_region
),
pts AS (
    -- 행마다 난수 3개: 권역 선택(u), Box-Muller 정규분포용(u1, u2). 1 - random()은 (0, 1] 이라 ln(0)을 피한다
    SELECT g, random() AS u, 1 - random() AS u1, random() AS u2
    FROM generate_series(1, :count) AS g
),
placed AS (
    SELECT p.g, r.name AS region_name,
           r.lat + (sqrt(-2 * ln(p.u1)) * cos(2 * pi() * p.u2)) * r.sigma_km / 111.0 AS lat,
           r.lng + (sqrt(-2 * ln(p.u1)) * sin(2 * pi() * p.u2)) * r.sigma_km / (111.0 * cos(radians(r.lat))) AS lng
    FROM pts p
    CROSS JOIN LATERAL (
        SELECT * FROM region WHERE region.cum >= p.u ORDER BY region.cum LIMIT 1
    ) r
)
SELECT false,
       lat,
       lng,
       ST_SetSRID(ST_MakePoint(lng, lat), 4326)::geography,
       now(),
       now(),
       '[측정용] ' || region_name || ' 가짜주소 ' || g,
       '[측정용] 정비소 ' || g,
       'perf-shop-' || g || '@perf.heavyorder.test',
       -- bcrypt('perf1234!'), 정비소 계정으로 로그인할 일은 없지만 회원가입과 같은 형식으로 넣는다
       '$2y$10$Py.DeCWcItXQvzXZCRKzWebUaqwPN3gL1bwVahruon8fI8gFPKU06',
       '010-' || lpad(((g / 10000) % 10000)::text, 4, '0') || '-' || lpad((g % 10000)::text, 4, '0'),
       'REPAIR_SHOP'
FROM placed;

-- 부하 테스트 로그인용 기사 계정 (GET /driver/repair-shops는 DRIVER 역할만 호출 가능)
INSERT INTO members (deleted, latitude, longitude, location, created_at, updated_at, excavator_model_id,
                     email, password, phone_number, role)
VALUES (false, 37.5665, 126.9780, ST_SetSRID(ST_MakePoint(126.9780, 37.5665), 4326)::geography, now(), now(), (SELECT min(model_id) FROM excavator_models),
        'perf-driver@perf.heavyorder.test',
        '$2y$10$Py.DeCWcItXQvzXZCRKzWebUaqwPN3gL1bwVahruon8fI8gFPKU06',
        '010-0000-0000', 'DRIVER');

COMMIT;

ANALYZE members;

-- 적재 결과 확인
SELECT count(*) FILTER (WHERE email LIKE 'perf-shop-%')                     AS perf_shops,
       count(*) FILTER (WHERE email NOT LIKE 'perf-%')                      AS other_shops,
       count(*)                                                             AS total_active_shops
FROM members
WHERE role = 'REPAIR_SHOP' AND deleted = false;

SELECT CASE
           WHEN business_name IS NULL THEN '?'
           WHEN address LIKE '[측정용] 서울%' THEN '서울'
           WHEN address LIKE '[측정용] 경기%' OR address LIKE '[측정용] 인천%' THEN '경기·인천'
           ELSE '지방'
       END AS area,
       count(*) AS shops,
       round(100.0 * count(*) / sum(count(*)) OVER (), 1) AS pct
FROM members
WHERE email LIKE 'perf-shop-%'
GROUP BY 1
ORDER BY 2 DESC;
