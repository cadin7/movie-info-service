package hu.informula.movie.info.service.controller;

import hu.informula.movie.info.service.model.ApiSource;
import hu.informula.movie.info.service.model.dto.MovieListResponse;
import hu.informula.movie.info.service.service.MovieService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping("{movieTitle}")
    public MovieListResponse searchMovies(final @PathVariable String movieTitle, final @RequestParam ApiSource api) {
        log.info("Received movie search request: title={}, api={}", movieTitle, api);

        if (movieTitle == null || movieTitle.isBlank()) {
            throw new IllegalArgumentException("Movie title cannot be empty");
        }

        return movieService.searchMovies(movieTitle, api);
    }
}
