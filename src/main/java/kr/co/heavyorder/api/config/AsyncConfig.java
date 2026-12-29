package kr.co.heavyorder.api.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    /**
     * 푸시 알림 전용 스레드 풀.
     * ThreadPoolExecutor는 core 스레드가 모두 바쁘면 먼저 큐에 쌓고, 큐가 가득 찬 뒤에야 max까지 스레드를 늘린다.
     */
    @Bean(name = "pushExecutor")
    public ThreadPoolTaskExecutor pushExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("push-");
        return executor;
    }

    /** void를 반환하는 @Async 메서드에서 난 예외는 호출한 쪽으로 전파되지 않으므로 여기서 로그로 남긴다 */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) ->
                log.error("비동기 작업 실패: {}.{}", method.getDeclaringClass().getSimpleName(), method.getName(), ex);
    }
}
