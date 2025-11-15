package hu.informula.movie.info.service.model.dto.tmdb;

import lombok.Builder;

import java.util.List;

@Builder
public record TmdbCreditsResponse(
        Integer id,
        List<TmdbCrewMember> crew
) {
}
