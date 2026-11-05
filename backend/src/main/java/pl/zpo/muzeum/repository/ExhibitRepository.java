package pl.zpo.muzeum.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.zpo.muzeum.model.Exhibit;

public interface ExhibitRepository extends JpaRepository<Exhibit, Long> {

    List<Exhibit> findByRoomIdOrderBySlotAsc(Long roomId);

    boolean existsByRoomIdAndSlot(Long roomId, int slot);

    boolean existsByRoomIdAndSlotGreaterThanEqual(Long roomId, int slot);

    long countByRoomId(Long roomId);

    long countByArtistId(Long artistId);
}
