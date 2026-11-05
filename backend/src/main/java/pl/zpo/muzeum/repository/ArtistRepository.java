package pl.zpo.muzeum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.zpo.muzeum.model.Artist;

public interface ArtistRepository extends JpaRepository<Artist, Long> {
}
