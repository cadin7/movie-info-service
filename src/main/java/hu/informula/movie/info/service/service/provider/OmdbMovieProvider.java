package hu.informula.movie.info.service.service.provider;

import hu.informula.movie.info.service.exception.ExternalApiException;
import hu.informula.movie.info.service.model.dto.MovieSummary;
import hu.informula.movie.info.service.model.dto.omdb.OmdbDetailResponse;
import hu.informula.movie.info.service.model.dto.omdb.OmdbSearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Service("OMDB")
@RequiredArgsConstructor
public class OmdbMovieProvider implements MovieProvider {

    private final WebClient webClient;

    @Value("${omdb.api.key}")
    private String apiKey;

    @Value("${omdb.api.url}")
    private String baseUrl;

    @Override
    public List<MovieSummary> searchMovies(final String title) {
        log.debug("Searching movies on OMDb for title: {}", title);

        try {
            final var searchResponse = performSearch(title);

            if (searchResponse == null || searchResponse.search() == null || searchResponse.search().isEmpty()) {
                log.debug("No movies found on OMDb for title: {}", title);
                return List.of();
            }

            return Flux.fromIterable(searchResponse.search())
                    .flatMap(item -> fetchMovieDetails(item.imdbId()))
                    .collectList()
                    .block();

        } catch (Exception e) {
            log.error("Error searching movies on OMDb", e);
            throw new ExternalApiException("Failed to fetch data from OMDb API", e);
        }
    }

    private OmdbSearchResponse performSearch(final String title) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host(baseUrl.replace("https://", "").replace("http://", ""))
                        .queryParam("s", title)
                        .queryParam("apikey", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(OmdbSearchResponse.class)
                .block();
    }

    private Mono<MovieSummary> fetchMovieDetails(final String imdbId) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host(baseUrl.replace("https://", "").replace("http://", ""))
                        .queryParam("i", imdbId)
                        .queryParam("apikey", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(OmdbDetailResponse.class)
                .map(this::mapToMovieSummary)
                .onErrorResume(e -> {
                    log.warn("Failed to fetch details for IMDb ID: {}", imdbId, e);
                    return Mono.empty();
                });
    }

    private MovieSummary mapToMovieSummary(final OmdbDetailResponse detail) {
        final var directors = parseDirectors(detail.director());

        return MovieSummary.builder()
                .title(detail.title())
                .year(detail.year())
                .directors(directors)
                .build();
    }

    private List<String> parseDirectors(final String directorString) {
        if (directorString == null || directorString.isBlank() || "N/A".equalsIgnoreCase(directorString)) {
            return List.of();
        }
        return Arrays.stream(directorString.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
