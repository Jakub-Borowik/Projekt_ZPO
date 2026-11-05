package pl.zpo.muzeum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.zpo.muzeum.model.Room;

/**
 * Repozytorium = dostęp do tabeli "rooms". Spring Data sam generuje implementację:
 * findAll, findById, save, deleteById itd. dostajemy "za darmo" z JpaRepository.
 */
public interface RoomRepository extends JpaRepository<Room, Long> {

    /** Spring tworzy zapytanie na podstawie nazwy metody: ... WHERE lower(name) = lower(?) */
    boolean existsByNameIgnoreCase(String name);
}
