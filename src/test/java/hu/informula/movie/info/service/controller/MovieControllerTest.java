package hu.informula.movie.info.service.controller;

import hu.informula.movie.info.service.exception.GlobalExceptionHandler;
import hu.informula.movie.info.service.exception.MovieNotFoundException;
import hu.informula.movie.info.service.model.ApiSource;
import hu.informula.movie.info.service.model.dto.MovieListResponse;
import hu.informula.movie.info.service.model.dto.MovieSummary;
import hu.informula.movie.info.service.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovieController")
class MovieControllerTest {

    @Mock
    private MovieService movieService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        reset(movieService);
        final var controller = new MovieController(movieService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    @Nested
    @DisplayName("GET /movies/{title}")
    class SearchMoviesEndpoint {

        @Test
        @DisplayName("returns payload when service finds matches")
        void givenValidParamsWhenMoviesExistThenReturnPayload() throws Exception {
            final var movies = MovieListResponse.builder()
                .movies(List.of(
                    MovieSummary.builder()
                        .title("Inception")
                        .year("2010")
                        .directors(List.of("Christopher Nolan"))
                        .build()
                ))
                .build();

            when(movieService.searchMovies(anyString(), any(ApiSource.class))).thenReturn(movies);

            mockMvc.perform(get("/movies/Inception").param("api", "OMDB"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movies").isArray())
                .andExpect(jsonPath("$.movies[0].title").value("Inception"))
                .andExpect(jsonPath("$.movies[0].year").value("2010"))
                .andExpect(jsonPath("$.movies[0].directors[0]").value("Christopher Nolan"));
        }

        @Test
        @DisplayName("propagates not-found errors from the service")
        void givenServiceThrowsMovieNotFoundWhenCallingEndpointThenReturn404() throws Exception {
            when(movieService.searchMovies(anyString(), any(ApiSource.class)))
                .thenThrow(new MovieNotFoundException("No movies found"));

            mockMvc.perform(get("/movies/Unknown").param("api", "OMDB"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Movie not found"));
        }

        @Test
        @DisplayName("returns 400 when API param missing")
        void givenMissingApiParamWhenCallingEndpointThenReturn400() throws Exception {
            mockMvc.perform(get("/movies/Inception"))
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("returns 400 when API param invalid")
        void givenInvalidApiParamWhenCallingEndpointThenReturn400() throws Exception {
            mockMvc.perform(get("/movies/Inception").param("api", "INVALID"))
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("supports TMDB source")
        void givenTmdbSourceWhenMoviesExistThenReturnPayload() throws Exception {
            final var movies = MovieListResponse.builder()
                .movies(List.of(
                    MovieSummary.builder()
                        .title("Test Movie")
                        .year("2020")
                        .directors(List.of("Test Director"))
                        .build()
                ))
                .build();

            when(movieService.searchMovies(anyString(), any(ApiSource.class))).thenReturn(movies);

            mockMvc.perform(get("/movies/Test").param("api", "TMDB"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movies[0].title").value("Test Movie"));
        }
    }
}
