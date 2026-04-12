package kr.co.heavyorder.api.application;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import kr.co.heavyorder.api.domain.PushToken;
import kr.co.heavyorder.api.domain.PushTokenRepository;
import kr.co.heavyorder.api.domain.event.ReservationCreatedEvent;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.reservation.Reservation;
import kr.co.heavyorder.api.web.dto.PushNotificationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Profile("!test")
@RequiredArgsConstructor
public class PushNotificationService {

    private final PushTokenRepository pushTokenRepository;
    private final FirebaseMessaging firebaseMessaging;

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

    @Transactional
    @EventListener(ReservationCreatedEvent.class)
    public void handleReservationCreated(ReservationCreatedEvent event) {
        Reservation reservation = event.reservation();
        Member repairShop = reservation.getRepairShop();
        Member driver = reservation.getDriver();
        sendNotification(
                repairShop.getId(),
                "새 예약 요청",
                driver.getPhoneNumber() + "님이 예약을 요청했습니다."
        );
    }

    @Transactional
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
