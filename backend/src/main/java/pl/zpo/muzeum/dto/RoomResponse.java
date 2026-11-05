package pl.zpo.muzeum.dto;

import pl.zpo.muzeum.model.Room;

/** Dane sali zwracane do frontendu (JSON). */
public record RoomResponse(
        Long id,
        String name,
        String description,
        int slotCount,
        long exhibitCount
) {
    public static RoomResponse from(Room room, long exhibitCount) {
        return new RoomResponse(room.getId(), room.getName(), room.getDescription(),
                room.getSlotCount(), exhibitCount);
    }
}
