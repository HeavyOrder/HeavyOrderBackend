#!/usr/bin/env bash
# 근처 정비소 검색 측정 실행기: 앱 재시작 -> k6 N회 반복 -> 회차별 GC/에러/자원 사용량 수집
#
# 사전 조건:
#   1. ./gradlew bootJar
#   2. docker compose --profile perf up -d          (DB + 측정용 앱 컨테이너)
#   3. perf/data/seed-repair-shops.sql 로 원하는 건수 적재
#
# 사용:
#   perf/run-nearby.sh <라벨 접두어> <VU 수> [반복 횟수=3] [결과 디렉터리=perf/results/baseline]
#   예) perf/run-nearby.sh baseline-10k-vu50 50
#
# 회차마다 남기는 파일 ({결과 디렉터리}/{라벨}-runN.*):
#   .json        k6 요약 (측정 구간만: p50/p95/p99, RPS, 실패율, 응답 건수)
#   .gc.json     측정 구간의 GC 정지 시간 요약 (perf/tools/gc_summary.py)
#   .app.txt     측정 중 앱 로그의 ERROR/OOM 줄 수와 예외 종류
#   .stats.txt   측정 구간 중간의 컨테이너 CPU/메모리 (docker stats)
set -euo pipefail

PREFIX=$1
VUS=$2
RUNS=${3:-3}
OUT=${4:-perf/results/baseline}
WARMUP_S=30
DURATION_S=60
APP=heavyorder-perf-app

cd "$(dirname "$0")/.."
mkdir -p "$OUT" perf/logs

now_iso() { python3 -c 'from datetime import datetime,timezone,timedelta; import sys; print((datetime.now(timezone.utc)+timedelta(seconds=int(sys.argv[1]))).astimezone().isoformat(timespec="seconds"))' "${1:-0}"; }

echo "== 앱 재시작 (조합마다 새 JVM, GC 로그 초기화)"
RESTARTED=$(now_iso)
docker compose --profile perf restart app >/dev/null
for _ in $(seq 1 90); do
  docker logs --since "$RESTARTED" "$APP" 2>&1 | grep -q "Started ApiApplication" && curl -s -o /dev/null localhost:8080/auth/login && break
  sleep 1
done

for i in $(seq 1 "$RUNS"); do
  LABEL="$PREFIX-run$i"
  START=$(now_iso)
  MEASURE_START=$(now_iso $WARMUP_S)
  echo "--- $LABEL (start $START)"

  # 측정 구간 한가운데에서 컨테이너 자원 사용량을 한 번 기록
  ( sleep $((WARMUP_S + DURATION_S / 2)); docker stats --no-stream --format '{{.Name}} cpu={{.CPUPerc}} mem={{.MemUsage}}' "$APP" heavyorder-db > "$OUT/$LABEL.stats.txt" ) &
  STATS_PID=$!

  k6 run -q -e VUS="$VUS" -e WARMUP=${WARMUP_S}s -e DURATION=${DURATION_S}s \
    -e LABEL="$LABEL" -e SUMMARY_DIR="$OUT" perf/k6/nearby-repair-shops.js 2>&1 | grep -E "p50|RPS|정비소 수|level=error" || true
  END=$(now_iso)
  wait $STATS_PID || true

  python3 -I perf/tools/gc_summary.py perf/logs/gc.log "$MEASURE_START" "$END" > "$OUT/$LABEL.gc.json" || true
  {
    echo "window: $START ~ $END"
    echo "error_lines: $(docker logs --since "$START" "$APP" 2>&1 | grep -c ' ERROR ' || true)"
    echo "oom_lines: $(docker logs --since "$START" "$APP" 2>&1 | grep -c 'OutOfMemoryError' || true)"
    echo "exceptions:"
    docker logs --since "$START" "$APP" 2>&1 | grep -oE '[a-zA-Z.]+(Exception|Error):' | sort | uniq -c | sort -nr | head -10 || true
  } > "$OUT/$LABEL.app.txt"
  python3 -c 'import json,sys; g=json.load(open(sys.argv[1])); print("GC 정지 %(pauseCount)s회, 합 %(pauseTotalMs)sms (%(pauseRatioPct)s%%), 최대 %(pauseMaxMs)sms, Full GC %(fullGcCount)s회" % g)' "$OUT/$LABEL.gc.json" || true
  sleep 10
done
