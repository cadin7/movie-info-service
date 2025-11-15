package hu.informula.movie.info.service.model.dto.omdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record OmdbDetailResponse(
        @JsonProperty("Title")
        String title,

        @JsonProperty("Year")
        String year,

        @JsonProperty("Director")
        String director,

        @JsonProperty("imdbID")
        String imdbId,

        @JsonProperty("Response")
        String response
) {
}
