"""두 방식의 근처 정비소 응답이 같은지 비교한다 (perf/run-compare.sh가 저장한 응답 파일 기준).

사용:
  python3 perf/tools/compare_responses.py perf/logs/responses/10k A C

좌표마다 출력:
  건수, 정비소 집합 일치 여부, 순서 일치 여부, distanceKm가 다른 건수, 나머지 필드가 다른 건수, 응답 본문 완전 일치 여부
"""
import glob
import json
import os
import sys


def load(path: str) -> dict:
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def main() -> None:
    directory, left, right = sys.argv[1], sys.argv[2], sys.argv[3]
    rows = []
    for left_path in sorted(glob.glob(os.path.join(directory, f"{left}-*.json"))):
        origin = os.path.basename(left_path)[len(left) + 1:-len(".json")]
        right_path = os.path.join(directory, f"{right}-{origin}.json")
        a, b = load(left_path), load(right_path)
        da, db = a["data"], b["data"]
        ids_a, ids_b = [s["id"] for s in da], [s["id"] for s in db]
        by_id_b = {s["id"]: s for s in db}
        common = [s for s in da if s["id"] in by_id_b]
        distance_diff = sum(1 for s in common if s["distanceKm"] != by_id_b[s["id"]]["distanceKm"])
        other_diff = sum(1 for s in common
                         if {k: v for k, v in s.items() if k != "distanceKm"}
                         != {k: v for k, v in by_id_b[s["id"]].items() if k != "distanceKm"})
        rows.append({
            "origin": origin,
            "count": [len(da), len(db)],
            "sameSet": set(ids_a) == set(ids_b),
            "sameOrder": ids_a == ids_b,
            "distanceKmDiff": distance_diff,
            "otherFieldDiff": other_diff,
            "identicalBody": a == b,
        })
    print(json.dumps(rows, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
