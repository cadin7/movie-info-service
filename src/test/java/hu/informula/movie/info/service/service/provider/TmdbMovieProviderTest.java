package hu.informula.movie.info.service.service.provider;

import hu.informula.movie.info.service.support.MockWebServerTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TmdbMovieProvider")
class TmdbMovieProviderTest extends MockWebServerTestSupport {

    private TmdbMovieProvider provider;

    @BeforeEach
    void initProvider() {
        provider = new TmdbMovieProvider(webClient);
        ReflectionTestUtils.setField(provider, "apiKey", "test-key");
        ReflectionTestUtils.setField(provider, "baseUrl", "api.themoviedb.org");
        ReflectionTestUtils.setField(provider, "version", "3");
    }

    @Nested
    @DisplayName("searchMovies")
    class SearchMovies {

        @Test
        @DisplayName("returns mapped summaries when TMDB responds")
        void givenSearchAndCreditsResponseWhenRequestingMoviesThenReturnSummaries() {
            enqueueJsonResponse("""
                    {
                      "results":[{"id":1,"title":"Inception","release_date":"2010-07-16"}],
                      "total_results":1
                    }
                    """);
            enqueueJsonResponse("""
                    {
                      "crew":[{"name":"Christopher Nolan","job":"Director"}]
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
        @DisplayName("returns empty list when no TMDB matches")
        void givenNoResultsWhenSearchingThenReturnEmptyList() {
            enqueueJsonResponse("""
                    {
                      "results":[],
                      "total_results":0
                    }
                    """);

            final var results = provider.searchMovies("Unknown");

            assertTrue(results.isEmpty());
        }

        @Test
        @DisplayName("filters directors out of crew list")
        void givenMixedCrewWhenFetchingCreditsThenKeepDirectorsOnly() {
            enqueueJsonResponse("""
                    {
                      "results":[{"id":99,"title":"Test","release_date":"2020-01-01"}],
                      "total_results":1
                    }
                    """);
            enqueueJsonResponse("""
                    {
                      "crew":[
                        {"name":"John Doe","job":"Director"},
                        {"name":"Jane Producer","job":"Producer"},
                        {"name":"Bob Director","job":"Director"}
                      ]
                    }
                    """);

            final var results = provider.searchMovies("Test");

            assertAll(
                    () -> assertEquals(1, results.size()),
                    () -> assertEquals(2, results.getFirst().directors().size()),
                    () -> assertTrue(results.getFirst().directors().contains("John Doe")),
                    () -> assertTrue(results.getFirst().directors().contains("Bob Director")),
                    () -> assertEquals("2020", results.getFirst().year())
            );
        }
    }

}
