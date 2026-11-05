package pl.zpo.muzeum.dto;

import pl.zpo.muzeum.model.Artist;

public record ArtistResponse(Long id, String name, String bio) {

    public static ArtistResponse from(Artist artist) {
        return new ArtistResponse(artist.getId(), artist.getName(), artist.getBio());
    }
}
