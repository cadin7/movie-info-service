package hu.informula.movie.info.service.integration;

import hu.informula.movie.info.service.repository.SearchQueryRepository;
import hu.informula.movie.info.service.service.provider.MovieProvider;
import hu.informula.movie.info.service.support.MovieSummaryTestFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.main.allow-bean-definition-overriding=true"
)
@Testcontainers
@DisplayName("MovieInfoService integration")
@Import(MovieInfoServiceIntegrationTest.TestConfig.class)
class MovieInfoServiceIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("movie_info_test")
            .withUsername("test")
            .withPassword("test");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    private final MovieProvider omdbProvider;

    private final TestRestTemplate restTemplate;
    private final SearchQueryRepository searchQueryRepository;

    @Autowired
    MovieInfoServiceIntegrationTest(final TestRestTemplate restTemplate,
                                    final SearchQueryRepository searchQueryRepository,
                                    @Qualifier("OMDB") final MovieProvider omdbProvider) {
        this.restTemplate = restTemplate;
        this.searchQueryRepository = searchQueryRepository;
        this.omdbProvider = omdbProvider;
    }

    @DynamicPropertySource
    static void configureProperties(final DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
    }

    @Nested
    @DisplayName("GET /movies - OMDb")
    class OmdbFlow {

        @Test
        @DisplayName("returns payload when OMDb finds movies")
        void givenOmdbSuccessWhenRequestingMoviesThenReturnBody() {
            when(omdbProvider.searchMovies("Inception"))
                    .thenReturn(List.of(MovieSummaryTestFactory.sample("Inception")));

            final var response = restTemplate.getForEntity("/movies/Inception?api=OMDB", String.class);

            assertAll(
                    () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                    () -> assertTrue(response.getBody().contains("\"Title\":\"Inception\"")),
                    () -> assertTrue(response.getBody().contains("\"Year\":\"2000\"")),
                    () -> assertTrue(response.getBody().contains("\"Director\"")),
                    () -> assertTrue(response.getBody().contains("Sample Director"))
            );
        }

        @Test
        @DisplayName("returns 404 when OMDb has no matches")
        void givenOmdbReturnsNothingWhenRequestingMoviesThenReceive404() {
            when(omdbProvider.searchMovies("GhostMovie")).thenReturn(List.of());

            final var response = restTemplate.getForEntity("/movies/GhostMovie?api=OMDB", String.class);

            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }

        @Test
        @DisplayName("persists query asynchronously")
        void givenSuccessfulRequestWhenCompletingFlowThenPersistSearchQuery() throws InterruptedException {
            when(omdbProvider.searchMovies("TestMovie"))
                    .thenReturn(List.of(MovieSummaryTestFactory.sample("Test Movie")));

            final var baseline = searchQueryRepository.count();

            restTemplate.getForEntity("/movies/TestMovie?api=OMDB", String.class);
            Thread.sleep(500); // wait for async persistence

            assertTrue(searchQueryRepository.count() > baseline);
        }
    }
    static class TestConfig {

        @Bean(name = "OMDB")
        MovieProvider omdbProvider() {
            return Mockito.mock(MovieProvider.class);
        }
    }
}
