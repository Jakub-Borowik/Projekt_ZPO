package pl.zpo.muzeum.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.zpo.muzeum.model.ExhibitCategory;

public record ExhibitRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 2000) String description,
        @NotNull ExhibitCategory category,
        Integer year,
        @Size(max = 500) String modelUrl,
        @NotNull @Min(0) Integer slot,
        @NotNull Long roomId,
        Long artistId
) {
}
