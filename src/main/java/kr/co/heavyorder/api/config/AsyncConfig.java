package kr.co.heavyorder.api.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.RejectedExecutionHandler;

@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    /**
     * 푸시 알림 전용 스레드 풀.
     * ThreadPoolExecutor는 core 스레드가 모두 바쁘면 먼저 큐에 쌓고, 큐가 가득 찬 뒤에야 max까지 스레드를 늘린다.
     * max 스레드까지 모두 바쁘고 큐도 가득 차면 새 푸시는 버리고 WARN 로그만 남긴다.
     */
    @Bean(name = "pushExecutor")
    public ThreadPoolTaskExecutor pushExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("push-");
        executor.setRejectedExecutionHandler(discardWithWarnLog());
        return executor;
    }

    /**
     * 큐가 가득 찼을 때 작업을 버리고 로그를 남긴다.
     * 거절된 작업은 @Async가 감싼 객체라 메서드 인자(대상 회원, 제목)는 알 수 없고, 풀 상태만 남긴다.
     */
    static RejectedExecutionHandler discardWithWarnLog() {
        return (task, pool) -> log.warn(
                "pushExecutor 큐가 가득 차 푸시 작업 1건을 버렸습니다. activeThreads={}, poolSize={}, queueSize={}",
                pool.getActiveCount(), pool.getPoolSize(), pool.getQueue().size());
    }

    /** void를 반환하는 @Async 메서드에서 난 예외는 호출한 쪽으로 전파되지 않으므로 여기서 로그로 남긴다 */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) ->
                log.error("비동기 작업 실패: {}.{}", method.getDeclaringClass().getSimpleName(), method.getName(), ex);
    }
}
