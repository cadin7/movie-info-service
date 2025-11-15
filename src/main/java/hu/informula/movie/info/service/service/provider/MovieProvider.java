package hu.informula.movie.info.service.service.provider;

import hu.informula.movie.info.service.model.dto.MovieSummary;

import java.util.List;

public interface MovieProvider {
    List<MovieSummary> searchMovies(final String title);
}
