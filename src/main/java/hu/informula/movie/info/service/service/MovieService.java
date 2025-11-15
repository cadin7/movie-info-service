package hu.informula.movie.info.service.service;

import hu.informula.movie.info.service.exception.MovieNotFoundException;
import hu.informula.movie.info.service.model.ApiSource;
import hu.informula.movie.info.service.model.dto.MovieListResponse;
import hu.informula.movie.info.service.model.entity.SearchQuery;
import hu.informula.movie.info.service.repository.SearchQueryRepository;
import hu.informula.movie.info.service.service.provider.MovieProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovieService {

    private final Map<String, MovieProvider> providers;
    private final SearchQueryRepository searchQueryRepository;

    @Cacheable(cacheNames = "movies", key = "#api.name() + ':' + #title.toLowerCase().trim()")
    public MovieListResponse searchMovies(final String title, final ApiSource api) {
        log.info("Searching movies with title: {} using API: {}", title, api);

        final var normalizedTitle = title.trim();

        persistSearchQuery(normalizedTitle, api);

        final var provider = providers.get(api.name());
        if (provider == null) {
            throw new IllegalArgumentException("No provider found for API: " + api);
        }

        final var movies = provider.searchMovies(normalizedTitle);

        if (movies == null || movies.isEmpty()) {
            throw new MovieNotFoundException("No movies found for title: " + normalizedTitle);
        }

        log.info("Found {} movies for title: {}", movies.size(), normalizedTitle);

        return MovieListResponse.builder()
                .movies(movies)
                .build();
    }

    @Async
    protected void persistSearchQuery(final String titleNormalized, final ApiSource apiSource) {
        try {
            final var searchQuery = SearchQuery.builder()
                    .title(titleNormalized.toLowerCase())
                    .apiSource(apiSource)
                    .requestedAt(Instant.now())
                    .build();

            searchQueryRepository.save(searchQuery);
            log.debug("Persisted search query: {} - {}", titleNormalized, apiSource);
        } catch (Exception e) {
            log.error("Failed to persist search query", e);
        }
    }
}
