#!/usr/bin/env bash
# 세 방식(A 기존 / B PostGIS 인덱스 없음 / C PostGIS + GiST)을 같은 데이터에서 같은 순서로 측정한다.
#
# 사용:
#   JAR_A=<기존 방식 jar> JAR_CURRENT=<현재 코드 jar> perf/run-compare.sh <규모 라벨> <건수>
#   예) JAR_A=/tmp/jars/baseline-e615994.jar JAR_CURRENT=/tmp/jars/current.jar perf/run-compare.sh 10k 10000
#
#   JAR_A       : baseline 커밋(e615994)에서 ./gradlew bootJar 로 만든 jar
#   JAR_CURRENT : 현재 코드에서 ./gradlew bootJar 로 만든 jar
#
# 순서와 캐시 통제:
#   1. DB 볼륨을 지우고 새로 만든다 → 현재 코드 앱으로 Flyway V1~V3 적용 → 측정 데이터 적재 → VACUUM ANALYZE
#      (규모마다 새 DB라 이전 규모의 삭제 행(dead tuple)이나 캐시가 남지 않는다)
#   2. 방식마다: 인덱스 상태 설정 → 앱 jar 교체 → DB 컨테이너 재시작(shared_buffers 비움)
#      → VU 10 3회, VU 50 3회 (run-nearby.sh가 조합마다 앱 컨테이너를 재시작하고 매 회 30초 워밍업)
#   3. 방식마다 측정이 끝난 직후 같은 앱으로 서울 8개 좌표 응답을 저장한다 (A와 C의 응답 비교용)
#   순서는 A → B → C로 고정한다. A는 location을 읽지 않으므로 인덱스는 V3가 만든 상태 그대로 둔다.
set -euo pipefail

SIZE=$1
COUNT=$2
JAR_A=${JAR_A:?JAR_A 필요}
JAR_CURRENT=${JAR_CURRENT:?JAR_CURRENT 필요}
OUT=perf/results/postgis
RESP=perf/logs/responses/$SIZE
APP=heavyorder-perf-app

cd "$(dirname "$0")/.."
mkdir -p "$OUT" "$RESP" build/libs

psql_db() { docker compose exec -T db psql -q -U heavyorder -d heavyorder "$@"; }

wait_db() {
  for _ in $(seq 1 60); do
    docker compose exec -T db pg_isready -U heavyorder -d heavyorder >/dev/null 2>&1 && return 0
    sleep 1
  done
  echo "DB 기동 실패" >&2; exit 1
}

wait_app() {
  local since=$1
  for _ in $(seq 1 90); do
    docker logs --since "$since" "$APP" 2>&1 | grep -q "Started ApiApplication" && return 0
    sleep 1
  done
  echo "앱 기동 실패" >&2; exit 1
}

now_iso() { python3 -c 'from datetime import datetime,timezone; print(datetime.now(timezone.utc).astimezone().isoformat(timespec="seconds"))'; }

save_responses() {
  local method=$1
  curl -s -c "$RESP/cookie" -H 'Content-Type: application/json' -X POST localhost:8080/auth/login \
    -d '{"email":"perf-driver@perf.heavyorder.test","password":"perf1234!"}' >/dev/null
  # k6 스크립트와 같은 서울 8개 좌표
  while read -r name lat lng; do
    curl -s -b "$RESP/cookie" "localhost:8080/driver/repair-shops?lat=$lat&lng=$lng&radius=5" > "$RESP/$method-$name.json"
  done <<'EOF'
gangnam 37.4979 127.0276
seoul-station 37.5547 126.9707
jamsil 37.5133 127.1001
hongdae 37.5572 126.9245
yeouido 37.5216 126.9243
nowon 37.6551 127.0613
guro-digital 37.4852 126.9015
magoknaru 37.5667 126.8272
EOF
}

echo "== [$SIZE] 새 DB 준비 ($(now_iso))"
docker compose --profile perf down -v >/dev/null 2>&1
docker compose up -d db >/dev/null 2>&1
wait_db
cp "$JAR_CURRENT" build/libs/api-0.0.1-SNAPSHOT.jar
SINCE=$(now_iso)
docker compose --profile perf up -d app >/dev/null 2>&1
wait_app "$SINCE"
psql_db -v count="$COUNT" < perf/data/seed-repair-shops.sql | grep -A3 total_active_shops
psql_db -c "VACUUM ANALYZE members;"

for METHOD in A B C; do
  case $METHOD in
    A) JAR=$JAR_A;       PREFIX=a-java;            psql_db < perf/sql/location-index-create.sql ;;
    B) JAR=$JAR_CURRENT; PREFIX=b-postgis-noindex; psql_db < perf/sql/location-index-drop.sql ;;
    C) JAR=$JAR_CURRENT; PREFIX=c-postgis-gist;    psql_db < perf/sql/location-index-create.sql ;;
  esac
  echo "== [$SIZE] 방식 $METHOD ($PREFIX) 시작 ($(now_iso)), 인덱스: $(psql_db -Atc "SELECT count(*) FROM pg_indexes WHERE indexname='idx_members_location'")"
  cp "$JAR" build/libs/api-0.0.1-SNAPSHOT.jar
  docker compose restart db >/dev/null 2>&1
  wait_db

  perf/run-nearby.sh "$PREFIX-$SIZE-vu10" 10 3 "$OUT"
  perf/run-nearby.sh "$PREFIX-$SIZE-vu50" 50 3 "$OUT"
  save_responses "$METHOD"
done
echo "== [$SIZE] 완료 ($(now_iso))"
