package pl.zpo.muzeum.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zpo.muzeum.dto.ArtistRequest;
import pl.zpo.muzeum.dto.ArtistResponse;
import pl.zpo.muzeum.exception.BusinessRuleException;
import pl.zpo.muzeum.exception.NotFoundException;
import pl.zpo.muzeum.model.Artist;
import pl.zpo.muzeum.repository.ArtistRepository;
import pl.zpo.muzeum.repository.ExhibitRepository;

@Service
@Transactional
public class ArtistService {

    private final ArtistRepository artistRepository;
    private final ExhibitRepository exhibitRepository;

    public ArtistService(ArtistRepository artistRepository, ExhibitRepository exhibitRepository) {
        this.artistRepository = artistRepository;
        this.exhibitRepository = exhibitRepository;
    }

    @Transactional(readOnly = true)
    public List<ArtistResponse> findAll() {
        return artistRepository.findAll(Sort.by("id")).stream()
                .map(ArtistResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArtistResponse findById(Long id) {
        return ArtistResponse.from(getArtist(id));
    }

    public ArtistResponse create(ArtistRequest request) {
        Artist saved = artistRepository.save(new Artist(request.name(), request.bio()));
        return ArtistResponse.from(saved);
    }

    public ArtistResponse update(Long id, ArtistRequest request) {
        Artist artist = getArtist(id);
        artist.setName(request.name());
        artist.setBio(request.bio());
        return ArtistResponse.from(artist);
    }

    public void delete(Long id) {
        Artist artist = getArtist(id);
        if (exhibitRepository.countByArtistId(id) > 0) {
            throw new BusinessRuleException("Artysta ma przypisane eksponaty – nie można go usunąć");
        }
        artistRepository.delete(artist);
    }

    @Transactional(readOnly = true)
    public Artist getArtist(Long id) {
        return artistRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Artysta", id));
    }
}
