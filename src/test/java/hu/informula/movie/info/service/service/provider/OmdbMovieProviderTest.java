package hu.informula.movie.info.service.service.provider;

import hu.informula.movie.info.service.support.MockWebServerTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OmdbMovieProvider")
class OmdbMovieProviderTest extends MockWebServerTestSupport {

    private OmdbMovieProvider provider;

    @BeforeEach
    void initProvider() {
        provider = new OmdbMovieProvider(webClient);
        ReflectionTestUtils.setField(provider, "apiKey", "test-key");
        ReflectionTestUtils.setField(provider, "baseUrl", "www.omdbapi.com");
    }

    @Nested
    @DisplayName("searchMovies")
    class SearchMovies {

        @Test
        @DisplayName("returns detailed summaries when OMDb responds")
        void givenSearchResponseWhenFetchingDetailsThenReturnSummaries() {
            enqueueJsonResponse("""
                    {
                      "Search": [
                        {"Title":"Inception","Year":"2010","imdbID":"tt1375666","Type":"movie"}
                      ],
                      "Response":"True"
                    }
                    """);
            enqueueJsonResponse("""
                    {
                      "Title":"Inception",
                      "Year":"2010",
                      "Director":"Christopher Nolan",
                      "Response":"True"
                    }
                    """);

            final var results = provider.searchMovies("Inception");

            assertAll(
                    () -> assertEquals(1, results.size()),
                    () -> assertEquals("Inception", results.getFirst().title()),
                    () -> assertEquals("2010", results.getFirst().year()),
                    () -> assertEquals("Christopher Nolan", results.getFirst().directors().getFirst())
            );
        }

        @Test
        @DisplayName("returns empty list when search yields nothing")
        void givenNoSearchMatchesWhenCallingProviderThenReturnEmptyList() {
            enqueueJsonResponse("""
                    {
                      "Response":"False",
                      "Error":"Movie not found!"
                    }
                    """);

            final var results = provider.searchMovies("Unknown");

            assertTrue(results.isEmpty());
        }

        @Test
        @DisplayName("splits comma-separated directors")
        void givenMultipleDirectorsWhenFetchingDetailsThenParseList() {
            enqueueJsonResponse("""
                    {
                      "Search": [
                        {"Title":"Test","Year":"2020","imdbID":"tt1","Type":"movie"}
                      ],
                      "Response":"True"
                    }
                    """);
            enqueueJsonResponse("""
                    {
                      "Title":"Test",
                      "Year":"2020",
                      "Director":"John Doe, Jane Smith",
                      "Response":"True"
                    }
                    """);

            final var results = provider.searchMovies("Test");

            assertAll(
                    () -> assertEquals(1, results.size()),
                    () -> assertEquals(2, results.getFirst().directors().size()),
                    () -> assertTrue(results.getFirst().directors().contains("John Doe")),
                    () -> assertTrue(results.getFirst().directors().contains("Jane Smith"))
            );
        }
    }

}
