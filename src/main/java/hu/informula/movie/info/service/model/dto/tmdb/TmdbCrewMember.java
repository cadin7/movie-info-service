package hu.informula.movie.info.service.model.dto.tmdb;

import lombok.Builder;

@Builder
public record TmdbCrewMember(
        String name,
        String job,
        String department
) {
}
