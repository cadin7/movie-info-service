package hu.informula.movie.info.service.model.dto.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record TmdbSearchItem(
        Integer id,
        String title,

        @JsonProperty("release_date")
        String releaseDate,

        @JsonProperty("overview")
        String overview
) {
}
