package hu.informula.movie.info.service.model.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record MovieListResponse(
        List<MovieSummary> movies
) {
}
