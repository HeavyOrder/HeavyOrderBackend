"""GC 로그(-Xlog:gc*:...:time,uptime,level,tags)에서 지정한 시간 구간의 GC 정지 시간을 요약한다.

사용:
  python3 perf/tools/gc_summary.py perf/logs/gc.log <시작 ISO 시각> <끝 ISO 시각>
  예) python3 perf/tools/gc_summary.py perf/logs/gc.log 2026-12-19T07:40:30+0900 2026-12-19T07:41:30+0900

출력(JSON): 구간 내 GC 정지 횟수, 정지 시간 합/최대, 구간 대비 정지 비율, Full GC 횟수,
GC 직후 힙 사용량 최대값, OutOfMemory 관련 로그 수
"""
import json
import re
import sys
from datetime import datetime

LINE = re.compile(r"^\[(?P<time>[^\]]+)\]\[[^\]]+\]\[[^\]]+\]\[gc\s*\] GC\(\d+\) (?P<kind>Pause [^()]+(?:\s*\([^)]*\))*?)\s*"
                  r"(?P<before>\d+)M->(?P<after>\d+)M\((?P<cap>\d+)M\) (?P<ms>[\d.]+)ms")


def parse_time(s: str) -> datetime:
    return datetime.strptime(s, "%Y-%m-%dT%H:%M:%S.%f%z") if "." in s else datetime.strptime(s, "%Y-%m-%dT%H:%M:%S%z")


def main() -> None:
    path, start_s, end_s = sys.argv[1], sys.argv[2], sys.argv[3]
    start, end = parse_time(start_s), parse_time(end_s)
    pauses, full_gc, max_after, oom = [], 0, 0, 0
    with open(path, encoding="utf-8") as f:
        for line in f:
            if ("OutOfMemory" in line or "To-space exhausted" in line) and line.startswith("["):
                if start <= parse_time(line[1:line.index("]")]) <= end:
                    oom += 1
            m = LINE.match(line)
            if not m:
                continue
            t = parse_time(m["time"])
            if not (start <= t <= end):
                continue
            ms = float(m["ms"])
            pauses.append(ms)
            if m["kind"].startswith("Pause Full"):
                full_gc += 1
            max_after = max(max_after, int(m["after"]))
    window_ms = (end - start).total_seconds() * 1000
    print(json.dumps({
        "window": [start_s, end_s],
        "pauseCount": len(pauses),
        "pauseTotalMs": round(sum(pauses), 1),
        "pauseMaxMs": round(max(pauses), 1) if pauses else 0,
        "pauseRatioPct": round(100 * sum(pauses) / window_ms, 2),
        "fullGcCount": full_gc,
        "maxHeapAfterGcMB": max_after,
        "oomOrExhaustedLines": oom,
    }, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
