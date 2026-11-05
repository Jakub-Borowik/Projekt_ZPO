package pl.zpo.muzeum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.zpo.muzeum.model.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByNameIgnoreCase(String name);
}
