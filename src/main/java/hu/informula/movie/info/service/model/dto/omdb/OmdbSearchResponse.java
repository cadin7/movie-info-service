package hu.informula.movie.info.service.model.dto.omdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.List;

@Builder
public record OmdbSearchResponse(
        @JsonProperty("Search")
        List<OmdbSearchItem> search,

        String totalResults,

        @JsonProperty("Response")
        String response
) {
}
