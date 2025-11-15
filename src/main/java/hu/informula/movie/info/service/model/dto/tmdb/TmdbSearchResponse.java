package hu.informula.movie.info.service.model.dto.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;

@Builder
public record TmdbSearchResponse(
        Integer page,
        List<TmdbSearchItem> results,

        @JsonProperty("total_pages")
        Integer totalPages,

        @JsonProperty("total_results")
        Integer totalResults
) {
}
