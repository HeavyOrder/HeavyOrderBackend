-- 정비소 반경 검색을 DB(PostGIS)에서 처리하기 위한 위치 컬럼.
-- geography는 지구 타원체(WGS84) 기준으로 거리를 미터 단위로 계산한다.
-- 기존 latitude/longitude는 당분간 유지하고, 애플리케이션이 두 값을 함께 저장한다.
ALTER TABLE members ADD COLUMN location geography(Point, 4326);

-- 기존 행 채우기. ST_MakePoint는 (x=경도, y=위도) 순서다.
UPDATE members
SET location = ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)::geography
WHERE latitude IS NOT NULL
  AND longitude IS NOT NULL;
