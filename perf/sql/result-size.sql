-- 요청 1번당 DB → 앱으로 넘어오는 쿼리 결과 크기 (pg_column_size 합, 바이트)
-- 각 방식이 실제로 실행하는 SQL을 그대로 감싸서 결과 행의 크기를 더한다. (프로토콜 오버헤드 제외)
-- 실행: docker compose exec -T db psql -U heavyorder -d heavyorder < perf/sql/result-size.sql
--
-- A(기존): Hibernate가 findByRoleAndDeletedFalse로 실행하는 SQL (DB statement 로그에서 확인한 원문). 검색 좌표와 무관하다.
-- B/C(PostGIS): MemberRepository.findNearbyRepairShops 네이티브 쿼리. 좌표마다 다르므로 k6와 같은 서울 8개 좌표, 반경 5km로 잰다.
-- 참고: baseline(#89) 때 쓴 sum(pg_column_size(m.*))는 테이블 전체 컬럼 기준이라 A가 읽지 않는 location까지 더해진다.

SELECT 'A (기존, 실제 SQL)' AS method,
       count(*) AS rows,
       sum(pg_column_size(t.*)) AS bytes
FROM (SELECT m1_0.member_id, m1_0.address, m1_0.business_name, m1_0.created_at, m1_0.deleted, m1_0.deleted_at,
             m1_0.email, m1_0.excavator_model_id, m1_0.latitude, m1_0.longitude, m1_0.password, m1_0.phone_number,
             m1_0.role, m1_0.updated_at
      FROM members m1_0
      WHERE m1_0.role = 'REPAIR_SHOP' AND m1_0.deleted = false) t
UNION ALL
SELECT 'A (baseline 방식, m.*)', count(*), sum(pg_column_size(m.*))
FROM members m
WHERE m.role = 'REPAIR_SHOP' AND m.deleted = false;

WITH origins(name, lat, lng) AS (VALUES
    ('강남역', 37.4979, 127.0276), ('서울역', 37.5547, 126.9707), ('잠실역', 37.5133, 127.1001),
    ('홍대입구역', 37.5572, 126.9245), ('여의도역', 37.5216, 126.9243), ('노원역', 37.6551, 127.0613),
    ('구로디지털단지역', 37.4852, 126.9015), ('마곡나루역', 37.5667, 126.8272)),
per_origin AS (
    SELECT o.name, count(*) AS rows, sum(pg_column_size(t.*)) AS bytes
    FROM origins o
    CROSS JOIN LATERAL (
        SELECT m.member_id AS id, m.business_name AS businessName, m.address AS address, m.phone_number AS phoneNumber,
               ST_Distance(m.location, p.here, false) AS distanceMeters
        FROM members m,
             (SELECT CAST(ST_SetSRID(ST_MakePoint(o.lng, o.lat), 4326) AS geography) AS here) p
        WHERE m.role = 'REPAIR_SHOP'
          AND m.deleted = false
          AND ST_DWithin(m.location, p.here, 5000, false)
        ORDER BY m.location <-> p.here, m.member_id
    ) t
    GROUP BY o.name
)
SELECT 'B/C (PostGIS, 8개 좌표)' AS method,
       round(avg(rows)) AS avg_rows, min(rows) AS min_rows, max(rows) AS max_rows,
       round(avg(bytes)) AS avg_bytes, min(bytes) AS min_bytes, max(bytes) AS max_bytes
FROM per_origin;
