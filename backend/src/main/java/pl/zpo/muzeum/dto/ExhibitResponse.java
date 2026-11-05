package pl.zpo.muzeum.dto;

import pl.zpo.muzeum.model.Artist;
import pl.zpo.muzeum.model.Exhibit;
import pl.zpo.muzeum.model.ExhibitCategory;

/** Eksponat w formie JSON – z nazwą sali i artysty, żeby frontend nie musiał ich doczytywać. */
public record ExhibitResponse(
        Long id,
        String name,
        String description,
        ExhibitCategory category,
        Integer year,
        String modelUrl,
        int slot,
        Long roomId,
        String roomName,
        Long artistId,
        String artistName
) {
    public static ExhibitResponse from(Exhibit e) {
        Artist artist = e.getArtist();
        return new ExhibitResponse(
                e.getId(), e.getName(), e.getDescription(), e.getCategory(), e.getYear(),
                e.getModelUrl(), e.getSlot(),
                e.getRoom().getId(), e.getRoom().getName(),
                artist != null ? artist.getId() : null,
                artist != null ? artist.getName() : null);
    }
}
