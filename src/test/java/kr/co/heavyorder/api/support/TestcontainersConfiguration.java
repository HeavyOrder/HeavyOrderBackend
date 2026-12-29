package kr.co.heavyorder.api.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * 테스트용 PostgreSQL + PostGIS 컨테이너.
 * 운영과 같은 DB에서 Flyway 마이그레이션과 공간 쿼리를 검증하기 위해 H2 대신 사용한다.
 * 모든 테스트가 이 설정을 가져오므로, 테스트 공용 mock(FCM 클라이언트)도 여기서 함께 등록한다.
 */
@TestConfiguration(proxyBeanMethods = false)
@Import(FirebaseMessagingMockConfiguration.class)
public class TestcontainersConfiguration {

    private static final DockerImageName POSTGIS_IMAGE = DockerImageName
            .parse("imresamu/postgis:16-3.4")
            .asCompatibleSubstituteFor("postgres");

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(POSTGIS_IMAGE);
    }
}
