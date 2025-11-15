package hu.informula.movie.info.service.service.provider;

import hu.informula.movie.info.service.exception.ExternalApiException;
import hu.informula.movie.info.service.model.dto.MovieSummary;
import hu.informula.movie.info.service.model.dto.tmdb.TmdbCreditsResponse;
import hu.informula.movie.info.service.model.dto.tmdb.TmdbCrewMember;
import hu.informula.movie.info.service.model.dto.tmdb.TmdbSearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Service("TMDB")
@RequiredArgsConstructor
public class TmdbMovieProvider implements MovieProvider {

    private final WebClient webClient;

    @Value("${tmdb.api.key}")
    private String apiKey;

    @Value("${tmdb.api.url}")
    private String baseUrl;

    @Value("${tmdb.api.version}")
    private String version;

    @Override
    public List<MovieSummary> searchMovies(final String title) {
        log.debug("Searching movies on TMDB for title: {}", title);

        try {
            final var searchResponse = performSearch(title);

            if (searchResponse == null || searchResponse.results() == null || searchResponse.results().isEmpty()) {
                log.debug("No movies found on TMDB for title: {}", title);
                return List.of();
            }

            return Flux.fromIterable(searchResponse.results())
                    .flatMap(item -> fetchMovieCredits(item.id(), item.title(), item.releaseDate()))
                    .collectList()
                    .block();

        } catch (Exception e) {
            log.error("Error searching movies on TMDB", e);
            throw new ExternalApiException("Failed to fetch data from TMDB API", e);
        }
    }

    private TmdbSearchResponse performSearch(final String title) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host(baseUrl.replace("https://", "").replace("http://", ""))
                        .path("/" + version + "/search/movie")
                        .queryParam("api_key", apiKey)
                        .queryParam("query", title)
                        .queryParam("include_adult", "true")
                        .build())
                .retrieve()
                .bodyToMono(TmdbSearchResponse.class)
                .block();
    }

    private Mono<MovieSummary> fetchMovieCredits(final Integer movieId, final String title, final String releaseDate) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host(baseUrl.replace("https://", "").replace("http://", ""))
                        .path("/" + version + "/movie/{movieId}/credits")
                        .queryParam("api_key", apiKey)
                        .build(movieId))
                .retrieve()
                .bodyToMono(TmdbCreditsResponse.class)
                .map(credits -> mapToMovieSummary(title, releaseDate, credits))
                .onErrorResume(e -> {
                    log.warn("Failed to fetch credits for movie ID: {}", movieId, e);
                    return Mono.empty();
                });
    }

    private MovieSummary mapToMovieSummary(final String title, final String releaseDate, final TmdbCreditsResponse credits) {
        final var directors = extractDirectors(credits);
        final var year = extractYear(releaseDate);

        return MovieSummary.builder()
                .title(title)
                .year(year)
                .directors(directors)
                .build();
    }

    private List<String> extractDirectors(final TmdbCreditsResponse credits) {
        if (credits == null || credits.crew() == null) {
            return List.of();
        }

        return credits.crew().stream()
                .filter(member -> "Director".equalsIgnoreCase(member.job()))
                .map(TmdbCrewMember::name)
                .toList();
    }

    private String extractYear(final String releaseDate) {
        if (releaseDate == null || releaseDate.isBlank()) {
            return "N/A";
        }

        final var parts = releaseDate.split("-");
        return parts.length > 0 ? parts[0] : "N/A";
    }
}
