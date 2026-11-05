package pl.zpo.muzeum.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.zpo.muzeum.model.Artist;
import pl.zpo.muzeum.model.Exhibit;
import pl.zpo.muzeum.model.ExhibitCategory;
import pl.zpo.muzeum.model.Room;
import pl.zpo.muzeum.repository.ArtistRepository;
import pl.zpo.muzeum.repository.ExhibitRepository;
import pl.zpo.muzeum.repository.RoomRepository;

/**
 * Wypełnia pustą bazę przykładowymi danymi przy starcie aplikacji,
 * żeby frontend od razu miał co wyświetlić. Jeśli w bazie są już sale – nic nie robi.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RoomRepository roomRepository;
    private final ArtistRepository artistRepository;
    private final ExhibitRepository exhibitRepository;

    public DataInitializer(RoomRepository roomRepository,
                           ArtistRepository artistRepository,
                           ExhibitRepository exhibitRepository) {
        this.roomRepository = roomRepository;
        this.artistRepository = artistRepository;
        this.exhibitRepository = exhibitRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (roomRepository.count() > 0) {
            return;
        }

        Room sculpture = roomRepository.save(new Room("Sala A – Rzeźba", "Rzeźba współczesna", 6));
        Room history = roomRepository.save(new Room("Sala B – Historia", "Militaria i przedmioty codzienne", 4));
        roomRepository.save(new Room("Sala C – Antyk", "Ceramika i rzeźba starożytna", 5));

        Artist unknown = artistRepository.save(new Artist("Autor nieznany", null));
        Artist student = artistRepository.save(new Artist("Jan Kowalski", "Przykładowy artysta"));

        // modelUrl = null -> frontend pokaże zastępczą bryłę, dopóki nie wgramy modelu.
        exhibitRepository.save(new Exhibit("Błękitna sfera", "Szklana kula na postumencie",
                ExhibitCategory.SCULPTURE, 2021, null, 0, sculpture, student));
        exhibitRepository.save(new Exhibit("Miedziany stożek", "Forma z blachy miedzianej",
                ExhibitCategory.SCULPTURE, 2019, null, 1, sculpture, student));
        exhibitRepository.save(new Exhibit("Hełm rycerski", "Replika hełmu z XIV wieku",
                ExhibitCategory.HISTORY, 1350, null, 0, history, unknown));
    }
}
