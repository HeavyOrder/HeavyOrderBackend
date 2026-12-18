package kr.co.heavyorder.api.application;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import kr.co.heavyorder.api.domain.event.WorkLogSavedEvent;
import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;
import kr.co.heavyorder.api.domain.excavator.MaintenanceRuleDto;
import kr.co.heavyorder.api.domain.maintenance.MaintenanceHistory;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.infra.repository.ExcavatorModelRepository;
import kr.co.heavyorder.api.infra.repository.MaintenanceHistoryRepository;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.infra.repository.WorkLogRepository;
import kr.co.heavyorder.api.web.dto.maintenance.MaintenanceRecordRequest;
import kr.co.heavyorder.api.web.dto.maintenance.MaintenanceRecordResponse;
import kr.co.heavyorder.api.web.dto.maintenance.MaintenanceStatusResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class MaintenanceService {

    // 교체 이력이 없을 때 누적 시간 계산의 시작점.
    // LocalDateTime.MIN은 PostgreSQL timestamp 범위(기원전 4713년~)를 벗어나 쿼리 파라미터로 쓸 수 없다.
    private static final LocalDateTime NO_REPLACEMENT_SINCE = LocalDateTime.of(1970, 1, 1, 0, 0);

    private final MaintenanceHistoryRepository historyRepository;
    private final MemberRepository memberRepository;
    private final ExcavatorModelRepository modelRepository;
    private final WorkLogRepository workLogRepository;
    private final ObjectMapper objectMapper;

    @Autowired(required = false)
    private PushNotificationService pushNotificationService;

    // 교체 완료 기록
    public MaintenanceRecordResponse record(Member loginMember, MaintenanceRecordRequest req) {
        ExcavatorModel model = modelRepository.findById(req.getExcavatorModelId())
                .orElseThrow(() -> new ResourceNotFound("존재하지 않는 굴착기 기종입니다."));

        List<MaintenanceRuleDto> rules = parseRules(model.getMaintenanceRules());
        MaintenanceRuleDto rule = rules.stream()
                .filter(r -> r.partCode().equals(req.getPartCode()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFound("해당 부품 코드가 존재하지 않습니다: " + req.getPartCode()));

        MaintenanceHistory history = MaintenanceHistory.builder()
                .member(loginMember)
                .excavatorModel(model)
                .partCode(rule.partCode())
                .partName(rule.partName())
                .replacedAt(req.getReplacedAt())
                .note(req.getNote())
                .build();
        historyRepository.save(history);
        return MaintenanceRecordResponse.from(history);
    }

    // 내 교체 이력 목록
    @Transactional(readOnly = true)
    public List<MaintenanceRecordResponse> findMyRecords(Member loginMember) {
        return historyRepository.findByMemberOrderByReplacedAtDesc(loginMember).stream()
                .map(MaintenanceRecordResponse::from)
                .toList();
    }

    // 현재 부품별 상태 조회
    @Transactional(readOnly = true)
    public List<MaintenanceStatusResponse> getStatus(Member loginMember) {
        ExcavatorModel model = loginMember.getExcavatorModel();
        if (model == null) return Collections.emptyList();

        List<MaintenanceRuleDto> rules = parseRules(model.getMaintenanceRules());
        return rules.stream()
                .map(rule -> buildStatus(loginMember, model, rule))
                .toList();
    }

    // WorkLog 저장 이벤트 수신 → 교체주기 초과 여부 체크
    @EventListener
    public void onWorkLogSaved(WorkLogSavedEvent event) {
        Member member = memberRepository.findById(event.memberId()).orElse(null);
        ExcavatorModel model = modelRepository.findById(event.excavatorModelId()).orElse(null);
        if (member == null || model == null || model.getMaintenanceRules() == null) return;

        List<MaintenanceRuleDto> rules = parseRules(model.getMaintenanceRules());
        for (MaintenanceRuleDto rule : rules) {
            checkAndNotify(member, model, rule, event.addedHour(), event.isBreaker());
        }
    }

    private void checkAndNotify(Member member, ExcavatorModel model, MaintenanceRuleDto rule,
                                BigDecimal addedHour, boolean isBreaker) {
        Optional<MaintenanceHistory> last = historyRepository
                .findTopByMemberAndExcavatorModelAndPartCodeOrderByReplacedAtDesc(member, model, rule.partCode());
        LocalDateTime since = last.map(MaintenanceHistory::getReplacedAt).orElse(NO_REPLACEMENT_SINCE);

        if (rule.intervalHours() != null) {
            BigDecimal current = workLogRepository.sumWorkingHourAfter(member.getId(), model.getId(), since);
            BigDecimal prev = current.subtract(addedHour);
            BigDecimal threshold = BigDecimal.valueOf(rule.intervalHours());
            if (prev.compareTo(threshold) < 0 && current.compareTo(threshold) >= 0) {
                sendAlert(member, rule.partName(), current, threshold, false);
            }
        }

        if (rule.breakerIntervalHours() != null && isBreaker) {
            BigDecimal current = workLogRepository.sumBreakerWorkingHourAfter(member.getId(), model.getId(), since);
            BigDecimal prev = current.subtract(addedHour);
            BigDecimal threshold = BigDecimal.valueOf(rule.breakerIntervalHours());
            if (prev.compareTo(threshold) < 0 && current.compareTo(threshold) >= 0) {
                sendAlert(member, rule.partName(), current, threshold, true);
            }
        }
    }

    private MaintenanceStatusResponse buildStatus(Member member, ExcavatorModel model, MaintenanceRuleDto rule) {
        Optional<MaintenanceHistory> last = historyRepository
                .findTopByMemberAndExcavatorModelAndPartCodeOrderByReplacedAtDesc(member, model, rule.partCode());
        LocalDateTime since = last.map(MaintenanceHistory::getReplacedAt).orElse(NO_REPLACEMENT_SINCE);
        LocalDateTime lastReplacedAt = last.map(MaintenanceHistory::getReplacedAt).orElse(null);

        BigDecimal accumulated = workLogRepository.sumWorkingHourAfter(member.getId(), model.getId(), since);
        BigDecimal accumulatedBreaker = workLogRepository.sumBreakerWorkingHourAfter(member.getId(), model.getId(), since);

        boolean overdue = rule.intervalHours() != null &&
                accumulated.compareTo(BigDecimal.valueOf(rule.intervalHours())) >= 0;
        boolean breakerOverdue = rule.breakerIntervalHours() != null &&
                accumulatedBreaker.compareTo(BigDecimal.valueOf(rule.breakerIntervalHours())) >= 0;

        return new MaintenanceStatusResponse(
                rule.partCode(),
                rule.partName(),
                rule.intervalHours(),
                rule.breakerIntervalHours(),
                accumulated,
                accumulatedBreaker,
                lastReplacedAt,
                overdue,
                breakerOverdue
        );
    }

    private void sendAlert(Member member, String partName, BigDecimal accumulated, BigDecimal threshold, boolean isBreaker) {
        String title = "정비 알림: " + partName + (isBreaker ? " (브레이커)" : "");
        String body = String.format("누적 가동시간 %.0fh가 교체 기준 %sh를 초과했습니다. 교체를 확인해 주세요.",
                accumulated.doubleValue(), threshold.toPlainString());
        if (pushNotificationService != null) {
            pushNotificationService.sendNotification(member.getId(), title, body);
        }
    }

    private List<MaintenanceRuleDto> parseRules(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("maintenanceRules JSON 파싱 실패: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
