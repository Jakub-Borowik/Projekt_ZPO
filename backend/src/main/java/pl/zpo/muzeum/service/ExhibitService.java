package pl.zpo.muzeum.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zpo.muzeum.dto.ExhibitRequest;
import pl.zpo.muzeum.dto.ExhibitResponse;
import pl.zpo.muzeum.exception.BusinessRuleException;
import pl.zpo.muzeum.exception.NotFoundException;
import pl.zpo.muzeum.model.Artist;
import pl.zpo.muzeum.model.Exhibit;
import pl.zpo.muzeum.model.Room;
import pl.zpo.muzeum.repository.ExhibitRepository;

@Service
@Transactional
public class ExhibitService {

    private final ExhibitRepository exhibitRepository;
    private final RoomService roomService;
    private final ArtistService artistService;

    public ExhibitService(ExhibitRepository exhibitRepository,
                          RoomService roomService,
                          ArtistService artistService) {
        this.exhibitRepository = exhibitRepository;
        this.roomService = roomService;
        this.artistService = artistService;
    }

    /** Wszystkie eksponaty albo – gdy podano roomId – tylko z jednej sali. */
    @Transactional(readOnly = true)
    public List<ExhibitResponse> findAll(Long roomId) {
        List<Exhibit> exhibits;
        if (roomId == null) {
            exhibits = exhibitRepository.findAll(Sort.by("id"));
        } else {
            roomService.getRoom(roomId); // 404, jeśli sala nie istnieje
            exhibits = exhibitRepository.findByRoomIdOrderBySlotAsc(roomId);
        }
        return exhibits.stream().map(ExhibitResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ExhibitResponse findById(Long id) {
        return ExhibitResponse.from(getExhibit(id));
    }

    public ExhibitResponse create(ExhibitRequest request) {
        Room room = roomService.getRoom(request.roomId());
        Artist artist = findArtistOrNull(request.artistId());
        checkSlot(room, request.slot());
        if (exhibitRepository.existsByRoomIdAndSlot(room.getId(), request.slot())) {
            throw new BusinessRuleException("Postument " + request.slot() + " w tej sali jest zajęty");
        }

        Exhibit exhibit = new Exhibit(request.name(), request.description(), request.category(),
                request.year(), request.modelUrl(), request.slot(), room, artist);
        return ExhibitResponse.from(exhibitRepository.save(exhibit));
    }

    public ExhibitResponse update(Long id, ExhibitRequest request) {
        Exhibit exhibit = getExhibit(id);
        Room room = roomService.getRoom(request.roomId());
        Artist artist = findArtistOrNull(request.artistId());
        checkSlot(room, request.slot());

        // Postument może być zajęty tylko przez ten sam eksponat (gdy go nie przesuwamy).
        boolean movedToOtherPlace = !room.getId().equals(exhibit.getRoom().getId())
                || request.slot() != exhibit.getSlot();
        if (movedToOtherPlace && exhibitRepository.existsByRoomIdAndSlot(room.getId(), request.slot())) {
            throw new BusinessRuleException("Postument " + request.slot() + " w tej sali jest zajęty");
        }

        exhibit.setName(request.name());
        exhibit.setDescription(request.description());
        exhibit.setCategory(request.category());
        exhibit.setYear(request.year());
        exhibit.setModelUrl(request.modelUrl());
        exhibit.setSlot(request.slot());
        exhibit.setRoom(room);
        exhibit.setArtist(artist);
        return ExhibitResponse.from(exhibit);
    }

    public void delete(Long id) {
        exhibitRepository.delete(getExhibit(id));
    }

    private Exhibit getExhibit(Long id) {
        return exhibitRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Eksponat", id));
    }

    private Artist findArtistOrNull(Long artistId) {
        return artistId == null ? null : artistService.getArtist(artistId);
    }

    private void checkSlot(Room room, int slot) {
        if (slot >= room.getSlotCount()) {
            throw new BusinessRuleException("Sala '" + room.getName() + "' ma tylko "
                    + room.getSlotCount() + " postumentów (numery 0-" + (room.getSlotCount() - 1) + ")");
        }
    }
}
