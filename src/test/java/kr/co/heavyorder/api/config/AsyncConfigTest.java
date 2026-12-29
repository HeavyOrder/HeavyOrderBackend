package kr.co.heavyorder.api.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.awaitility.Awaitility.await;

class AsyncConfigTest {

    private ThreadPoolTaskExecutor executor;
    private final CountDownLatch release = new CountDownLatch(1);

    @BeforeEach
    void setUp() {
        executor = new AsyncConfig().pushExecutor();
        executor.initialize();
    }

    @AfterEach
    void tearDown() {
        release.countDown();
        executor.shutdown();
    }

    @Test
    void 큐가_가득_차면_예외없이_작업을_버린다() {
        int capacity = executor.getMaxPoolSize() + executor.getQueueCapacity();
        for (int i = 0; i < capacity; i++) {
            executor.execute(this::blockUntilReleased);
        }
        await().untilAsserted(() -> assertThat(executor.getActiveCount()).isEqualTo(executor.getMaxPoolSize()));

        AtomicBoolean dropped = new AtomicBoolean(true);
        assertThatCode(() -> executor.execute(() -> dropped.set(false))).doesNotThrowAnyException();

        release.countDown();
        await().untilAsserted(() -> assertThat(executor.getThreadPoolExecutor().getCompletedTaskCount()).isEqualTo(capacity));
        assertThat(dropped).isTrue();
    }

    private void blockUntilReleased() {
        try {
            release.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
