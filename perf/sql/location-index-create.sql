-- 성능 측정용: members.location GiST 인덱스를 다시 만든다.
-- 정의는 src/main/resources/db/migration/V3__add_members_location_gist_index.sql과 같아야 한다.
CREATE INDEX IF NOT EXISTS idx_members_location ON members USING GIST (location);
ANALYZE members;
