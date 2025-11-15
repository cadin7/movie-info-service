package hu.informula.movie.info.service.model.dto.omdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record OmdbSearchItem(
        @JsonProperty("Title")
        String title,

        @JsonProperty("Year")
        String year,

        @JsonProperty("imdbID")
        String imdbId,

        @JsonProperty("Type")
        String type,

        @JsonProperty("Poster")
        String poster
) {
}
