package pl.zpo.muzeum.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zpo.muzeum.dto.RoomRequest;
import pl.zpo.muzeum.dto.RoomResponse;
import pl.zpo.muzeum.exception.BusinessRuleException;
import pl.zpo.muzeum.exception.NotFoundException;
import pl.zpo.muzeum.model.Room;
import pl.zpo.muzeum.repository.ExhibitRepository;
import pl.zpo.muzeum.repository.RoomRepository;

/**
 * Logika biznesowa dotycząca sal. Kontroler tylko przekazuje tu dane,
 * a serwis decyduje, co wolno zrobić, i rozmawia z repozytoriami.
 */
@Service
@Transactional
public class RoomService {

    private final RoomRepository roomRepository;
    private final ExhibitRepository exhibitRepository;

    /** Wstrzykiwanie zależności przez konstruktor – Spring sam poda gotowe repozytoria. */
    public RoomService(RoomRepository roomRepository, ExhibitRepository exhibitRepository) {
        this.roomRepository = roomRepository;
        this.exhibitRepository = exhibitRepository;
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> findAll() {
        // PostgreSQL bez sortowania może zmieniać kolejność wierszy, np. po edycji.
        return roomRepository.findAll(Sort.by("id")).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse findById(Long id) {
        return toResponse(getRoom(id));
    }

    public RoomResponse create(RoomRequest request) {
        if (roomRepository.existsByNameIgnoreCase(request.name())) {
            throw new BusinessRuleException("Sala o nazwie '" + request.name() + "' już istnieje");
        }
        Room room = new Room(request.name(), request.description(), request.slotCount());
        return toResponse(roomRepository.save(room));
    }

    public RoomResponse update(Long id, RoomRequest request) {
        Room room = getRoom(id);

        boolean nameChanged = !room.getName().equalsIgnoreCase(request.name());
        if (nameChanged && roomRepository.existsByNameIgnoreCase(request.name())) {
            throw new BusinessRuleException("Sala o nazwie '" + request.name() + "' już istnieje");
        }
        // Nie można usunąć postumentów, na których coś stoi.
        if (exhibitRepository.existsByRoomIdAndSlotGreaterThanEqual(id, request.slotCount())) {
            throw new BusinessRuleException(
                    "Nie można zmniejszyć sali do " + request.slotCount() + " postumentów – dalsze są zajęte");
        }

        room.setName(request.name());
        room.setDescription(request.description());
        room.setSlotCount(request.slotCount());
        // save() nie jest potrzebne – w transakcji Hibernate sam zapisze zmiany obiektu.
        return toResponse(room);
    }

    public void delete(Long id) {
        Room room = getRoom(id);
        if (exhibitRepository.countByRoomId(id) > 0) {
            throw new BusinessRuleException("Sala zawiera eksponaty – najpierw je usuń lub przenieś");
        }
        roomRepository.delete(room);
    }

    /** Używane też przez ExhibitService. */
    @Transactional(readOnly = true)
    public Room getRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sala", id));
    }

    private RoomResponse toResponse(Room room) {
        return RoomResponse.from(room, exhibitRepository.countByRoomId(room.getId()));
    }
}
