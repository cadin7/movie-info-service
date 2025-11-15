package hu.informula.movie.info.service.service;

import hu.informula.movie.info.service.exception.MovieNotFoundException;
import hu.informula.movie.info.service.model.ApiSource;
import hu.informula.movie.info.service.repository.SearchQueryRepository;
import hu.informula.movie.info.service.service.provider.MovieProvider;
import hu.informula.movie.info.service.support.MovieSummaryTestFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("MovieService")
class MovieServiceTest {

    private MovieProvider omdbProvider;
    private MovieProvider tmdbProvider;
    private SearchQueryRepository searchQueryRepository;
    private MovieService movieService;

    @BeforeEach
    void setUp() {
        omdbProvider = mock(MovieProvider.class);
        tmdbProvider = mock(MovieProvider.class);
        searchQueryRepository = mock(SearchQueryRepository.class);
        movieService = new MovieService(Map.of(
                "OMDB", omdbProvider,
                "TMDB", tmdbProvider
        ), searchQueryRepository);
    }

    @Nested
    @DisplayName("searchMovies")
    class SearchMovies {

        @Test
        @DisplayName("delegates to OMDB provider and returns response")
        void givenOmdbApiWhenMoviesExistThenReturnList() {
            final var expected = List.of(MovieSummaryTestFactory.sample("Inception"));
            when(omdbProvider.searchMovies("Inception")).thenReturn(expected);

            final var response = movieService.searchMovies("Inception", ApiSource.OMDB);

            assertAll(
                    () -> assertNotNull(response),
                    () -> assertEquals(1, response.movies().size()),
                    () -> assertEquals("Inception", response.movies().getFirst().title())
            );
            verify(omdbProvider).searchMovies("Inception");
            verify(searchQueryRepository).save(any());
            verifyNoInteractions(tmdbProvider);
        }

        @Test
        @DisplayName("delegates to TMDB provider when requested")
        void givenTmdbApiWhenMoviesExistThenReturnList() {
            final var expected = List.of(MovieSummaryTestFactory.sample("Matrix"));
            when(tmdbProvider.searchMovies("Matrix")).thenReturn(expected);

            final var response = movieService.searchMovies("Matrix", ApiSource.TMDB);

            assertAll(
                    () -> assertNotNull(response),
                    () -> assertEquals("Matrix", response.movies().getFirst().title())
            );
            verify(tmdbProvider).searchMovies("Matrix");
            verify(searchQueryRepository).save(any());
            verifyNoInteractions(omdbProvider);
        }

        @Test
        @DisplayName("trims and normalizes the incoming title")
        void givenTitleWithWhitespaceWhenSearchingThenProviderUsesTrimmedValue() {
            when(omdbProvider.searchMovies("Interstellar")).thenReturn(List.of(MovieSummaryTestFactory.sample("Interstellar")));

            movieService.searchMovies("  Interstellar  ", ApiSource.OMDB);

            verify(omdbProvider).searchMovies("Interstellar");
            verify(searchQueryRepository).save(argThat(entity -> "interstellar".equals(entity.getTitle())));
        }

        @Test
        @DisplayName("throws domain error when provider returns empty list")
        void givenEmptyProviderResponseWhenSearchingThenThrowMovieNotFound() {
            when(omdbProvider.searchMovies("Unknown")).thenReturn(List.of());

            assertThrows(MovieNotFoundException.class, () -> movieService.searchMovies("Unknown", ApiSource.OMDB));
        }

        @Test
        @DisplayName("throws domain error when provider returns null")
        void givenNullProviderResponseWhenSearchingThenThrowMovieNotFound() {
            when(omdbProvider.searchMovies("Broken")).thenReturn(null);

            assertThrows(MovieNotFoundException.class, () -> movieService.searchMovies("Broken", ApiSource.OMDB));
        }
    }
}
