package pl.zpo.muzeum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArtistRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 2000) String bio
) {
}
