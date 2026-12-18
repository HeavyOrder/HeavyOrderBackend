// 근처 정비소 검색(GET /driver/repair-shops) 부하 테스트
//
// 실행 예:
//   k6 run perf/k6/nearby-repair-shops.js
//   k6 run -e RADIUS_KM=10 -e VUS=100 -e DURATION=120s perf/k6/nearby-repair-shops.js
//   k6 run -e LABEL=baseline-10k-run1 -e SUMMARY_DIR=perf/results/baseline perf/k6/nearby-repair-shops.js
//
// 환경변수 (모두 선택):
//   BASE_URL      기본 http://localhost:8080
//   RADIUS_KM     검색 반경(km), 기본 5
//   VUS           동시 사용자 수, 기본 50
//   WARMUP        워밍업 시간, 기본 30s (측정 지표에서 제외)
//   DURATION      측정 시간, 기본 60s
//   EMAIL         로그인 계정, 기본 perf-driver@perf.heavyorder.test (perf/data/seed-repair-shops.sql이 생성)
//   PASSWORD      기본 perf1234!
//   LABEL         결과 파일 이름. SUMMARY_DIR과 함께 주면 {SUMMARY_DIR}/{LABEL}.json으로 요약을 저장
//
// 동작:
//   - setup()에서 기사 계정으로 한 번 로그인하고 JSESSIONID를 모든 VU가 같이 쓴다. (API가 세션 인증 + DRIVER 역할 필요)
//   - 워밍업(warmup)과 측정(measure)을 별도 시나리오로 나누고, 출력 지표는 phase:measure 태그만 집계한다.
//   - 요청마다 서울 좌표 중 하나를 무작위로 골라 한 지점만 반복 조회하지 않게 한다.
//   - think time 없이 연속 요청하는 closed model이다. (VU 수 = 동시에 처리 중인 요청 수 상한)
import http from 'k6/http';
import { check, fail } from 'k6';
import { Trend } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const RADIUS_KM = Number(__ENV.RADIUS_KM || 5);
const VUS = Number(__ENV.VUS || 50);
const WARMUP = __ENV.WARMUP || '30s';
const DURATION = __ENV.DURATION || '60s';
const EMAIL = __ENV.EMAIL || 'perf-driver@perf.heavyorder.test';
const PASSWORD = __ENV.PASSWORD || 'perf1234!';

// 검색 기준 좌표 (서울 주요 지점)
const ORIGINS = [
    { name: '강남역', lat: 37.4979, lng: 127.0276 },
    { name: '서울역', lat: 37.5547, lng: 126.9707 },
    { name: '잠실역', lat: 37.5133, lng: 127.1001 },
    { name: '홍대입구역', lat: 37.5572, lng: 126.9245 },
    { name: '여의도역', lat: 37.5216, lng: 126.9243 },
    { name: '노원역', lat: 37.6551, lng: 127.0613 },
    { name: '구로디지털단지역', lat: 37.4852, lng: 126.9015 },
    { name: '마곡나루역', lat: 37.5667, lng: 126.8272 },
];

// 응답에 담긴 정비소 수 (병목 분석용)
const resultCount = new Trend('result_count');

function seconds(d) {
    const m = /^(\d+)(ms|s|m)$/.exec(d);
    if (!m) throw new Error(`지원하지 않는 시간 형식: ${d}`);
    const n = Number(m[1]);
    return m[2] === 'ms' ? n / 1000 : m[2] === 'm' ? n * 60 : n;
}

export const options = {
    scenarios: {
        warmup: {
            executor: 'constant-vus',
            vus: VUS,
            duration: WARMUP,
            gracefulStop: '0s',
            tags: { phase: 'warmup' },
        },
        measure: {
            executor: 'constant-vus',
            vus: VUS,
            duration: DURATION,
            startTime: WARMUP,
            tags: { phase: 'measure' },
        },
    },
    summaryTrendStats: ['avg', 'min', 'med', 'p(90)', 'p(95)', 'p(99)', 'max'],
    // 측정 구간만 따로 집계하기 위해 phase:measure 서브 지표를 선언한다 (임계값 자체는 판정용이 아님)
    thresholds: {
        'http_req_duration{phase:measure}': ['max>=0'],
        'http_req_failed{phase:measure}': ['rate>=0'],
        'http_reqs{phase:measure}': ['count>=0'],
        'result_count{phase:measure}': ['max>=0'],
        'data_received{phase:measure}': ['count>=0'],
    },
};

export function setup() {
    const res = http.post(`${BASE_URL}/auth/login`, JSON.stringify({ email: EMAIL, password: PASSWORD }), {
        headers: { 'Content-Type': 'application/json' },
        tags: { phase: 'setup' },
    });
    const session = res.cookies.JSESSIONID && res.cookies.JSESSIONID[0];
    if (res.status !== 200 || !session) {
        fail(`로그인 실패: status=${res.status} body=${res.body}`);
    }
    return { sessionId: session.value };
}

export default function (data) {
    const origin = ORIGINS[Math.floor(Math.random() * ORIGINS.length)];
    const url = `${BASE_URL}/driver/repair-shops?lat=${origin.lat}&lng=${origin.lng}&radius=${RADIUS_KM}`;
    const res = http.get(url, {
        headers: { Cookie: `JSESSIONID=${data.sessionId}` },
        tags: { name: 'GET /driver/repair-shops' },
        timeout: '60s',
    });

    const ok = check(res, {
        'status 200': (r) => r.status === 200,
        'success true': (r) => r.status === 200 && r.json('success') === true,
    });
    if (ok) {
        resultCount.add(res.json('data').length);
    }
}

function metric(data, name) {
    const m = data.metrics[name];
    return m ? m.values : {};
}

function fmt(v, digits = 1) {
    return v === undefined ? '-' : Number(v).toFixed(digits);
}

export function handleSummary(data) {
    const d = metric(data, 'http_req_duration{phase:measure}');
    const reqs = metric(data, 'http_reqs{phase:measure}');
    const failed = metric(data, 'http_req_failed{phase:measure}');
    const count = metric(data, 'result_count{phase:measure}');
    const received = metric(data, 'data_received{phase:measure}');
    const rps = reqs.count / seconds(DURATION);
    // 요청당 수신 바이트 (헤더 포함, UTF-8 기준)
    const bytesPerReq = reqs.count ? received.count / reqs.count : undefined;

    const result = {
        label: __ENV.LABEL || null,
        config: { baseUrl: BASE_URL, radiusKm: RADIUS_KM, vus: VUS, warmup: WARMUP, duration: DURATION },
        measure: {
            requests: reqs.count,
            rps: rps,
            failRate: failed.rate,
            latencyMs: { avg: d.avg, p50: d.med, p90: d['p(90)'], p95: d['p(95)'], p99: d['p(99)'], max: d.max },
            resultCount: { avg: count.avg, min: count.min, max: count.max },
            bytesPerRequest: bytesPerReq,
        },
    };

    const text = [
        '',
        `=== 측정 구간 결과 (warmup ${WARMUP} 제외, measure ${DURATION}, VU ${VUS}, radius ${RADIUS_KM}km) ===`,
        `p50 ${fmt(d.med)} ms | p95 ${fmt(d['p(95)'])} ms | p99 ${fmt(d['p(99)'])} ms | avg ${fmt(d.avg)} ms | max ${fmt(d.max)} ms`,
        `RPS ${fmt(rps, 1)} (요청 ${reqs.count}건) | 실패율 ${fmt((failed.rate || 0) * 100, 2)}%`,
        `응답 정비소 수 avg ${fmt(count.avg, 0)} (min ${fmt(count.min, 0)}, max ${fmt(count.max, 0)}) | 요청당 수신 ${fmt((bytesPerReq || 0) / 1024, 1)} KB`,
        '',
    ].join('\n');

    const out = { stdout: text };
    if (__ENV.SUMMARY_DIR && __ENV.LABEL) {
        out[`${__ENV.SUMMARY_DIR}/${__ENV.LABEL}.json`] = JSON.stringify(result, null, 2);
    }
    return out;
}
