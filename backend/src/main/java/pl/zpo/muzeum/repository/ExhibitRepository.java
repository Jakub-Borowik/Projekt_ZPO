package pl.zpo.muzeum.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.zpo.muzeum.model.Exhibit;

public interface ExhibitRepository extends JpaRepository<Exhibit, Long> {

    /** Wszystkie eksponaty z danej sali, posortowane po numerze postumentu. */
    List<Exhibit> findByRoomIdOrderBySlotAsc(Long roomId);

    /** Czy postument w sali jest już zajęty? */
    boolean existsByRoomIdAndSlot(Long roomId, int slot);

    /** Czy w sali stoi coś na postumencie o numerze >= slot? (przy zmniejszaniu sali) */
    boolean existsByRoomIdAndSlotGreaterThanEqual(Long roomId, int slot);

    long countByRoomId(Long roomId);

    long countByArtistId(Long artistId);
}
