package pl.zpo.muzeum.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dane, które frontend wysyła przy tworzeniu/edycji sali (ciało POST/PUT).
 * Adnotacje walidacyjne są sprawdzane automatycznie dzięki @Valid w kontrolerze.
 */
public record RoomRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 1000) String description,
        @Min(1) @Max(50) int slotCount
) {
}
