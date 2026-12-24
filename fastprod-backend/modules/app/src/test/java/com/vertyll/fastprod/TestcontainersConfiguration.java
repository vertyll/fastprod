package com.vertyll.fastprod;

import java.time.Duration;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    // Kept equal to docker-compose.local.yml and the deployment.
    static final String POSTGRES_IMAGE = "postgres:18.7-alpine";
    static final String REDIS_IMAGE = "redis:8.12.2-alpine";

    // Spring stops the containers when the test context closes.
    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(POSTGRES_IMAGE).withStartupTimeout(Duration.ofMinutes(2)).withStartupAttempts(3);
    }

    @Bean
    @ServiceConnection(name = "redis")
    GenericContainer<?> redisContainer() {
        return new GenericContainer<>(REDIS_IMAGE).withStartupTimeout(Duration.ofMinutes(2))
            .withStartupAttempts(3)
            .withExposedPorts(6379);
    }
}
