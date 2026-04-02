package kr.co.heavyorder.api.application;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import kr.co.heavyorder.api.domain.PushToken;
import kr.co.heavyorder.api.domain.PushTokenRepository;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.web.dto.PushNotificationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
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
