package kr.co.heavyorder.api.support;

import com.google.firebase.messaging.FirebaseMessaging;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 테스트용 FCM 클라이언트 mock.
 * test 프로필에서는 FirebaseConfig(인증 파일을 읽어 실제 FCM 클라이언트를 만든다)가 빠지므로,
 * PushNotificationService가 의존하는 FirebaseMessaging만 mock으로 채운다.
 */
@TestConfiguration(proxyBeanMethods = false)
public class FirebaseMessagingMockConfiguration {

    @Bean
    FirebaseMessaging firebaseMessaging() {
        return Mockito.mock(FirebaseMessaging.class);
    }
}
