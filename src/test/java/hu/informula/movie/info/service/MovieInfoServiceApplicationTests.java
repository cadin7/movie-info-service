// ABOUTME: This test class verifies that the Spring Boot application context loads successfully.
// ABOUTME: Serves as a smoke test to catch basic configuration errors.
package hu.informula.movie.info.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class MovieInfoServiceApplicationTests {

    @DynamicPropertySource
    static void configureProperties(final DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:mysql://localhost:3306/test");
        registry.add("spring.datasource.username", () -> "test");
        registry.add("spring.datasource.password", () -> "test");
        registry.add("spring.data.redis.host", () -> "localhost");
        registry.add("spring.data.redis.port", () -> "6379");
        registry.add("omdb.api.key", () -> "test-key");
        registry.add("tmdb.api.key", () -> "test-key");
        registry.add("omdb.api.url", () -> "www.omdbapi.com");
        registry.add("tmdb.api.url", () -> "api.themoviedb.org");
    }

    @Test
    void contextLoads() {
    }

}
