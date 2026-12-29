package kr.co.heavyorder.api.application;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import kr.co.heavyorder.api.domain.PushPlatform;
import kr.co.heavyorder.api.domain.PushToken;
import kr.co.heavyorder.api.domain.PushTokenRepository;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.member.RoleType;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.infra.repository.ReservationRepository;
import kr.co.heavyorder.api.support.TestcontainersConfiguration;
import kr.co.heavyorder.api.web.dto.reservation.ReservationDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 예약 생성 푸시 알림이 트랜잭션 커밋 이후, 요청 스레드와 분리된 pushExecutor에서 실행되는지 검증한다.
 * 커밋 이후 동작을 봐야 하므로 테스트 클래스에 @Transactional을 붙이지 않고, 만든 데이터는 직접 지운다.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ReservationCreatedPushTest {

    /** 푸시가 "오지 않는다"를 확인할 때 기다리는 시간 */
    private static final Duration NO_PUSH_WAIT = Duration.ofMillis(500);

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private PushNotificationService pushNotificationService;

    @Autowired
    private FirebaseMessaging firebaseMessaging;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PushTokenRepository pushTokenRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Member driver;
    private Member repairShop;

    @BeforeEach
    void setUp() {
        Mockito.reset(firebaseMessaging);

        String suffix = UUID.randomUUID().toString();
        driver = memberRepository.save(Member.builder()
                .email("driver-" + suffix + "@test.com").password("pw").role(RoleType.DRIVER)
                .phoneNumber("010-1111-2222").build());
        repairShop = memberRepository.save(Member.builder()
                .email("shop-" + suffix + "@test.com").password("pw").role(RoleType.REPAIR_SHOP)
                .phoneNumber("010-3333-4444").businessName("테스트공업사").build());
        pushTokenRepository.save(PushToken.builder()
                .member(repairShop).token("token-" + suffix).platform(PushPlatform.ANDROID).build());
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.update("DELETE FROM reservations WHERE shop_id = ?", repairShop.getId());
        jdbcTemplate.update("DELETE FROM push_token WHERE user_id = ?", repairShop.getId());
        jdbcTemplate.update("DELETE FROM members WHERE member_id IN (?, ?)", driver.getId(), repairShop.getId());
    }

    @Test
    void 예약_생성_트랜잭션이_롤백되면_푸시를_보내지_않는다() throws Exception {
        transactionTemplate.executeWithoutResult(status -> {
            reservationService.registryReservation(driver, newReservation());
            status.setRollbackOnly();
        });

        await().during(NO_PUSH_WAIT).atMost(NO_PUSH_WAIT.multipliedBy(2))
                .untilAsserted(() -> verify(firebaseMessaging, never()).send(any(Message.class)));
    }

    @Test
    void 예약_생성이_커밋되면_푸시를_1회_보낸다() throws Exception {
        reservationService.registryReservation(driver, newReservation());

        await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> verify(firebaseMessaging, times(1)).send(any(Message.class)));
    }

    @Test
    void 푸시_리스너에서_예외가_나도_예약_생성은_성공한다() throws Exception {
        when(firebaseMessaging.send(any(Message.class))).thenThrow(new IllegalStateException("FCM 장애"));

        Long reservationId = reservationService.registryReservation(driver, newReservation());

        assertThat(reservationRepository.findById(reservationId)).isPresent();
        await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> verify(firebaseMessaging, times(1)).send(any(Message.class)));
    }

    @Test
    void 푸시_리스너는_요청_스레드가_아닌_pushExecutor_스레드에서_실행된다() throws Exception {
        AtomicReference<String> listenerThread = new AtomicReference<>();
        when(firebaseMessaging.send(any(Message.class))).thenAnswer(invocation -> {
            listenerThread.set(Thread.currentThread().getName());
            return "message-id";
        });
        String requestThread = Thread.currentThread().getName();

        reservationService.registryReservation(driver, newReservation());

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> assertThat(listenerThread.get()).isNotNull());
        assertThat(listenerThread.get())
                .isNotEqualTo(requestThread)
                .startsWith("push-");
    }

    @Test
    void 예약_생성_푸시의_FCM_호출_시점에는_트랜잭션이_없다() throws Exception {
        AtomicReference<Boolean> transactionActive = new AtomicReference<>();
        when(firebaseMessaging.send(any(Message.class))).thenAnswer(invocation -> {
            transactionActive.set(TransactionSynchronizationManager.isActualTransactionActive());
            return "message-id";
        });

        reservationService.registryReservation(driver, newReservation());

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> assertThat(transactionActive.get()).isNotNull());
        assertThat(transactionActive.get()).isFalse();
    }

    /** MaintenanceService처럼 트랜잭션 안에서 sendNotification을 부르면 기존처럼 그 트랜잭션 안에서 동기로 보낸다 */
    @Test
    void 트랜잭션_안에서_sendNotification을_호출하면_호출한_트랜잭션과_스레드에서_보낸다() throws Exception {
        AtomicReference<Boolean> transactionActive = new AtomicReference<>();
        AtomicReference<String> sendThread = new AtomicReference<>();
        when(firebaseMessaging.send(any(Message.class))).thenAnswer(invocation -> {
            transactionActive.set(TransactionSynchronizationManager.isActualTransactionActive());
            sendThread.set(Thread.currentThread().getName());
            return "message-id";
        });

        transactionTemplate.executeWithoutResult(status ->
                pushNotificationService.sendNotification(repairShop.getId(), "정비 알림: 유압오일", "본문"));

        verify(firebaseMessaging, times(1)).send(any(Message.class));
        assertThat(transactionActive.get()).isTrue();
        assertThat(sendThread.get()).isEqualTo(Thread.currentThread().getName());
    }

    private ReservationDTO newReservation() {
        ReservationDTO dto = new ReservationDTO(repairShop.getId(), LocalDateTime.now().plusDays(1).withNano(0));
        dto.setMemo("테스트 예약");
        return dto;
    }
}
