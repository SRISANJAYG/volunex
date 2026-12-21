package edu.sst.volunteershifthub.dto;

import java.util.Set;
import jakarta.validation.constraints.*;

public record VolunteerShiftReplaceRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 4096) String description,
        @NotEmpty Set<@NotBlank @Size(max = 255) String> tags,
        @NotNull @Positive Long ownerId
) {}
