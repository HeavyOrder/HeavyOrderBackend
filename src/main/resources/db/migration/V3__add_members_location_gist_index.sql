-- members.location 공간 인덱스 (ST_DWithin 반경 필터, <-> 거리 정렬에 사용).
-- 성능 측정에서 "인덱스 없음/있음"을 비교할 수 있도록 컬럼 추가(V2)와 분리했다.
-- 측정 시 끄고 켜는 방법: perf/sql/location-index-drop.sql, perf/sql/location-index-create.sql (docs/performance.md 참고)
CREATE INDEX idx_members_location ON members USING GIST (location);
