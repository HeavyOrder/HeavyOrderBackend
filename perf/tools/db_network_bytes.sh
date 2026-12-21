#!/usr/bin/env bash
# 요청 1번 동안 DB 컨테이너가 네트워크로 보낸 바이트(eth0 tx_bytes 증가량)를 잰다.
# 쿼리 결과 + PostgreSQL 프로토콜 오버헤드 + 같은 요청의 즐겨찾기 조회까지 포함한 "실제 전송량"이다.
#
# 사용: perf/tools/db_network_bytes.sh   (측정용 앱이 떠 있고, 부하가 없는 상태에서 실행)
# 출력: 서울 8개 좌표(반경 5km)별 바이트와 평균
set -euo pipefail
cd "$(dirname "$0")/../.."

COOKIE=$(mktemp)
trap 'rm -f "$COOKIE"' EXIT
tx() { docker compose exec -T db cat /sys/class/net/eth0/statistics/tx_bytes </dev/null; }

curl -s -c "$COOKIE" -H 'Content-Type: application/json' -X POST localhost:8080/auth/login \
  -d '{"email":"perf-driver@perf.heavyorder.test","password":"perf1234!"}' >/dev/null
# 첫 요청은 커넥션/캐시 준비 때문에 버린다
curl -s -o /dev/null -b "$COOKIE" "localhost:8080/driver/repair-shops?lat=37.4979&lng=127.0276&radius=5"

TOTAL=0; N=0
while read -r name lat lng; do
  before=$(tx)
  curl -s -o /dev/null -b "$COOKIE" "localhost:8080/driver/repair-shops?lat=$lat&lng=$lng&radius=5"
  after=$(tx)
  delta=$((after - before))
  echo "$name $delta"
  TOTAL=$((TOTAL + delta)); N=$((N + 1))
done <<'EOF'
강남역 37.4979 127.0276
서울역 37.5547 126.9707
잠실역 37.5133 127.1001
홍대입구역 37.5572 126.9245
여의도역 37.5216 126.9243
노원역 37.6551 127.0613
구로디지털단지역 37.4852 126.9015
마곡나루역 37.5667 126.8272
EOF
echo "평균 $((TOTAL / N))"
