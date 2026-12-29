package kr.co.heavyorder.api.application;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import kr.co.heavyorder.api.domain.PushToken;
import kr.co.heavyorder.api.domain.PushTokenRepository;
import kr.co.heavyorder.api.domain.event.ReservationCreatedEvent;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.infra.repository.ReservationRepository;
import kr.co.heavyorder.api.web.dto.PushNotificationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PushNotificationService {

    private final PushTokenRepository pushTokenRepository;
    private final FirebaseMessaging firebaseMessaging;
    private final ReservationRepository reservationRepository;

    @Transactional
    public void savePushToken(Member member, PushNotificationDTO dto) {
        boolean exists = pushTokenRepository.findByMemberIdAndToken(member.getId(), dto.token()).isPresent();
        if (!exists) {
            pushTokenRepository.save(PushToken.builder()
                    .member(member)
                    .token(dto.token())
                    .platform(dto.platform())
                    .build());
        }
    }

    @Transactional
    public void removePushToken(Member member, String token) {
        pushTokenRepository.deleteByMemberIdAndToken(member.getId(), token);
    }

    /**
     * 예약이 커밋된 뒤 pushExecutor 스레드에서 공업사에게 새 예약 푸시를 보낸다.
     * 트랜잭션을 열지 않는다. 푸시 대상은 리포지토리의 짧은 읽기 트랜잭션으로 DTO 조회하고,
     * FCM 호출은 트랜잭션 밖에서 하므로 외부 호출 동안 DB 커넥션을 잡지 않는다.
     */
    @Async("pushExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleReservationCreated(ReservationCreatedEvent event) {
        reservationRepository.findPushTargetById(event.reservationId())
                .ifPresentOrElse(
                        target -> sendNotification(
                                target.repairShopId(),
                                "새 예약 요청",
                                target.driverPhoneNumber() + "님이 예약을 요청했습니다."
                        ),
                        () -> log.warn("푸시 대상 예약을 찾을 수 없습니다. reservationId={}", event.reservationId())
                );
    }

    /**
     * 메서드 자체는 트랜잭션을 열지 않는다. 토큰 조회와 삭제는 리포지토리 메서드의 트랜잭션을 따른다.
     * - 트랜잭션 밖에서 호출(예약 생성 푸시): 조회/삭제만 짧은 트랜잭션, FCM 호출은 트랜잭션 없음
     * - 트랜잭션 안에서 호출(MaintenanceService): 조회/삭제/FCM 호출 모두 호출한 쪽 트랜잭션에 참여 (기존과 같음)
     */
    public void sendNotification(Long memberId, String title, String body) {
        List<PushToken> tokens = pushTokenRepository.findByMemberId(memberId);
        for (PushToken pushToken : tokens) {
            Message message = Message.builder()
                    .setToken(pushToken.getToken())
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .build();
            try {
                firebaseMessaging.send(message);
            } catch (FirebaseMessagingException e) {
                if (e.getMessagingErrorCode() != null &&
                        "UNREGISTERED".equals(e.getMessagingErrorCode().name())) {
                    pushTokenRepository.delete(pushToken);
                }
            }
        }
    }
}
