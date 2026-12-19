-- 성능 측정용: members.location GiST 인덱스를 끈다 ("PostGIS, 인덱스 없음" 측정).
-- 측정이 끝나면 location-index-create.sql로 반드시 되돌린다. Flyway 이력(V3)은 그대로 남는다.
DROP INDEX IF EXISTS idx_members_location;
ANALYZE members;
